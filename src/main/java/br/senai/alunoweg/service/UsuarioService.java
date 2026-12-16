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
import br.senai.alunoweg.dto.UsuarioAtualizacaoRequest;
import br.senai.alunoweg.entity.Aluno;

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


    @Transactional
    public UsuarioResponse editar(Long id, UsuarioAtualizacaoRequest request) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuário não encontrado."));

        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw conflito("Não é possível editar um usuário inativo.");
        }

        // Verifica duplicidades, ignorando o próprio usuário.
        if (usuarioRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw conflito("E-mail já cadastrado.");
        }

        if (usuarioRepository.existsByCpfAndIdNot(request.cpf(), id)) {
            throw conflito("CPF já cadastrado.");
        }

        if (usuarioRepository.existsByNumeroCadastroAndIdNot(
                request.numeroCadastro(), id)) {
            throw conflito("Número de cadastro já utilizado.");
        }

        // Atualiza os dados comuns a todos os usuários.
        usuario.setNome(request.nome());
        usuario.setNumeroCadastro(request.numeroCadastro());
        usuario.setCpf(request.cpf());
        usuario.setEmail(request.email());
        usuario.setDataNascimento(request.dataNascimento());

        // Só altera a senha se uma nova senha for informada.
        if (request.senha() != null && !request.senha().isBlank()) {
            usuario.setSenhaHash(passwordEncoder.encode(request.senha()));
        }

        // Atualizações específicas de Aluno.
        if (usuario instanceof Aluno aluno) {

            if (request.matricula() == null || request.matricula().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "A matrícula é obrigatória para alunos.");
            }

            if (request.turmaId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "A turma é obrigatória para alunos.");
            }

            if (alunoRepository.existsByMatriculaAndIdNot(
                    request.matricula(), id)) {
                throw conflito("Matrícula já cadastrada.");
            }

            Turma novaTurma = buscarTurmaAtiva(request.turmaId());

            Turma turmaAntiga = aluno.getTurma();

            // Atualiza a quantidade somente se houve transferência.
            if (!turmaAntiga.getId().equals(novaTurma.getId())) {

                turmaAntiga.setQuantidadeAlunos(
                        Math.max(0, turmaAntiga.getQuantidadeAlunos() - 1));

                novaTurma.setQuantidadeAlunos(
                        novaTurma.getQuantidadeAlunos() + 1);

                aluno.setTurma(novaTurma);
            }

            aluno.setMatricula(request.matricula());

        } else if (request.matricula() != null || request.turmaId() != null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Matrícula e turma só podem ser informadas para alunos.");
        }

        try {
            usuario = usuarioRepository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException e) {
            throw conflito("Já existe um usuário com esses dados.");
        }

        return usuarioMapper.toResponse(usuario);
    }


    @Transactional
    public UsuarioResponse inativar(Long id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuário não encontrado."));

        // Evita diminuir a quantidade de alunos mais de uma vez.
        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw conflito("Usuário já está inativo.");
        }

        usuario.setAtivo(false);

        // Se for aluno, atualiza a quantidade da turma.
        if (usuario instanceof Aluno aluno) {

            Turma turma = aluno.getTurma();

            if (turma != null) {
                turma.setQuantidadeAlunos(
                        Math.max(0, turma.getQuantidadeAlunos() - 1));
            }
        }

        usuario = usuarioRepository.saveAndFlush(usuario);

        return usuarioMapper.toResponse(usuario);
    }


    @Transactional
    public UsuarioResponse ativar(Long id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado."));

        // Verifica se o usuário já está ativo.
        if (Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Usuário já está ativo.");
        }

        // Reativa o usuário.
        usuario.setAtivo(true);

        // Se for aluno, atualiza a quantidade da turma.
        if (usuario instanceof Aluno aluno) {

            Turma turma = aluno.getTurma();

            if (turma != null) {
                turma.setQuantidadeAlunos(
                        turma.getQuantidadeAlunos() + 1);
            }
        }

        usuario = usuarioRepository.saveAndFlush(usuario);

        return usuarioMapper.toResponse(usuario);
    }



}