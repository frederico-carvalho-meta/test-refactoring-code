package br.com.lojasrenner.isldevolution.config.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.core.NamedThreadLocal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.jwt.JwtHelper;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.security.oauth2.provider.authentication.OAuth2AuthenticationDetails;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Slf4j
@Scope(scopeName = "prototype", proxyMode = ScopedProxyMode.TARGET_CLASS)
@Component("userStore")
public class UserStore {

    static final String USER_KEY = "user";

    private static final ThreadLocal<User> CURRENT_USER = new NamedThreadLocal<>("User Context");

    @Autowired
    private ObjectMapper mapper;

    /**
     * Remove o objeto User do ThreadLocal e MDC Context.
     */
    void clear() {
        CURRENT_USER.remove();
        MDC.remove(USER_KEY);
    }

    /**
     * Inclue o usuario no ThreadLocal e MDC Context.
     *
     * @param user
     */
    void setCurrentUser(User user) {
        CURRENT_USER.set(user);
        MDC.put(USER_KEY, String.format("%s", user.getUid()));
    }

    /**
     * Obtém o usuário atual.
     *
     * @return
     */
    public User getCurrentUser() {
        return CURRENT_USER.get();
    }

    @PostConstruct
    void initialize() {
        try {

            OAuth2Authentication authentication = (OAuth2Authentication) SecurityContextHolder.getContext().getAuthentication();

            if (authentication != null && authentication.isAuthenticated()) {

                OAuth2AuthenticationDetails details = (OAuth2AuthenticationDetails) authentication.getDetails();

                String claims = JwtHelper.decode(details.getTokenValue()).getClaims();

                setCurrentUser(new UserConverter.FromJson().apply(mapper, claims));
            }

        } catch (Exception e) { //NOSONAR
            log.error("Erro ao obter usuario: {}", e.getMessage());
        }
    }
}