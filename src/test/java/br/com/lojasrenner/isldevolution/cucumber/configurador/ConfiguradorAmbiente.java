package br.com.lojasrenner.isldevolution.cucumber.configurador;

import static java.text.MessageFormat.format;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ConfiguradorAmbiente {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void configurarAmbiente() throws Exception {
        limparBanco();
        resetarSequences();
        limparStubs();
    }

    private void limparBanco() {
    	
    }

    private void resetarSequences() {
        List<Map<String, Object>> sequences = jdbcTemplate.queryForList("SELECT * FROM INFORMATION_SCHEMA.SEQUENCES");
        sequences.forEach(sequence -> {
            String sequence_schema = (String) sequence.get("SEQUENCE_SCHEMA");
            String sequence_name = (String) sequence.get("SEQUENCE_NAME");
            jdbcTemplate.execute(format("ALTER SEQUENCE {0}.{1} RESTART WITH 1", sequence_schema, sequence_name));
        });
    }

    private void limparStubs() {
    }
}