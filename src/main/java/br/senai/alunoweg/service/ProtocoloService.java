package br.senai.alunoweg.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.Year;

@Service
public class ProtocoloService {

    private final JdbcTemplate jdbcTemplate;

    public ProtocoloService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String gerarProtocolo() {
        int ano = Year.now().getValue();

        jdbcTemplate.update("""
                INSERT INTO sequencia_protocolo (ano, ultimo_numero)
                VALUES (?, LAST_INSERT_ID(1))
                ON DUPLICATE KEY UPDATE ultimo_numero = LAST_INSERT_ID(ultimo_numero + 1)
                """, ano);

        Long numero = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        return String.format("%04d-%06d", ano, numero);
    }
}
