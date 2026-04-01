package br.com.lojasrenner.isldevolution.helper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.Map;
import java.util.TimeZone;

import static com.fasterxml.jackson.databind.DeserializationFeature.*;
import static com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS;

public final class JsonTestHelper {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        objectMapper.setTimeZone(TimeZone.getDefault());
        objectMapper.disable(WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.disable(ACCEPT_FLOAT_AS_INT);
        objectMapper.disable(FAIL_ON_UNKNOWN_PROPERTIES);
        objectMapper.disable(FAIL_ON_MISSING_CREATOR_PROPERTIES);
        objectMapper.enable(ACCEPT_EMPTY_STRING_AS_NULL_OBJECT);
        objectMapper.registerModule(new JavaTimeModule());
    }

    private JsonTestHelper() {
    }

    public static String gerarJsonString(Object retorno) {
        try {
            return objectMapper.writeValueAsString(retorno);
        } catch (Exception excecao) {
            excecao.printStackTrace();
            return null;
        }
    }
    
    public static Map<?, ?> gerarMap(String retorno) throws Exception {
    	return objectMapper.readValue(retorno, Map.class);
    }
}