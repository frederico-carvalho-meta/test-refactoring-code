package br.com.lojasrenner.isldevolution.config.security;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.function.BiFunction;

@Slf4j
public class UserConverter {

    /**
     * Converte de user para Json.
     */
    public static class ToJson implements BiFunction<ObjectMapper, User, String> {

        @Override
        public String apply(ObjectMapper mapper, User user) {
            try {
                return mapper.writeValueAsString(user);
            } catch (JsonProcessingException e) {
                log.error(e.getMessage(), e);
            }
            return null;
        }
    }

    /**
     * Converte de Json para User.
     */
    public static class FromJson implements BiFunction<ObjectMapper, String, User> {

        @Override
        public User apply(ObjectMapper mapper, String json) {
            try {
                return mapper.readValue(json, User.class);
            } catch (IOException e) {
                log.error(e.getMessage(), e);
            }
            return null;
        }
    }
}
