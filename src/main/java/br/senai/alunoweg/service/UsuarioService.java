package br.senai.alunoweg.service;

import br.senai.alunoweg.dto.UsuarioRequest;
import br.senai.alunoweg.dto.UsuarioResponse;
import br.senai.alunoweg.entity.Turma;
import br.senai.alunoweg.entity.Usuario;
import br.senai.alunoweg.enums.Perfil;
import br.senai.alunoweg.mapper.UsuarioMapper;
import br.senai.alunoweg.repository.AlunoRepository;
import br.senai.alunoweg.repository.TurmaRepository;
import br.senai.alunoweg.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final AlunoRepository alunoRepository;
    private final TurmaRepository turmaRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponse cadastrar(UsuarioRequest request) {
        validarDuplicidade(request);

        Turma turma = null;
        if (request.perfil() == Perfil.ALUNO)
        {
            turma = buscarTurmaAtiva(request.turmaId());
        }

        String senhaHash = passwordEncoder.encode(request.senha());
        Usuario usuario = usuarioMapper.toEntity(request, senhaHash, turma);

        try {

            usuario = usuarioRepository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Já existe um usuário com esses dados.");
        }

        if (turma != null) {
            turma.setQuantidadeAlunos(turma.getQuantidadeAlunos() + 1);
        }

        return usuarioMapper.toResponse(usuario);
    }

    @Transactional(readOnly = true)
    public Page<UsuarioResponse> listar(String busca, Perfil perfil, Pageable pageable) {
        String termo = (busca == null || busca.isBlank()) ? null : busca.trim();
        return usuarioRepository.buscar(termo, perfil, pageable)
                .map(usuarioMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id)
    {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuário não encontrado."));
        return usuarioMapper.toResponse(usuario);
    }

    private void validarDuplicidade(UsuarioRequest request)
    {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw conflito("E-mail já cadastrado.");
        }
        if (usuarioRepository.existsByCpf(request.cpf())) {
            throw conflito("CPF já cadastrado.");
        }
        if (usuarioRepository.existsByNumeroCadastro(request.numeroCadastro())) {
            throw conflito("Número de cadastro já utilizado.");
        }
        if (request.perfil() == Perfil.ALUNO
                && alunoRepository.existsByMatricula(request.matricula())) {
            throw conflito("Matrícula já cadastrada.");
        }
    }

    private Turma buscarTurmaAtiva(Long turmaId)
    {
        Turma turma = turmaRepository.findById(turmaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Turma não encontrada."));
        if (!turma.getAtivo()) {
            throw conflito("A turma informada está inativa.");
        }
        return turma;
    }

    private ResponseStatusException conflito(String mensagem) {

        return new ResponseStatusException(HttpStatus.CONFLICT, mensagem);
    }
}