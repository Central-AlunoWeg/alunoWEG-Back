package br.senai.alunoweg.service;

import br.senai.alunoweg.entity.Aluno;
import br.senai.alunoweg.repository.AlunoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AlunoLogadoService {

    private final AlunoRepository alunoRepository;

    public AlunoLogadoService(AlunoRepository alunoRepository) {
        this.alunoRepository = alunoRepository;
    }

    public Aluno buscarAluno(Long alunoId) {
        if (alunoId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe o cabeçalho X-Aluno-Id para identificar o aluno durante o desenvolvimento.");
        }

        return alunoRepository.findByIdAndAtivoTrue(alunoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Aluno não encontrado ou inativo."));
    }
}
