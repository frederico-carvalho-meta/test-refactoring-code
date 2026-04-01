package br.com.lojasrenner.isldevolution.service;

import br.com.lojasrenner.isldevolution.facade.AuthClient;
import br.com.lojasrenner.isldevolution.request.AuthRequest;
import br.com.lojasrenner.isldevolution.response.AuthResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;

@Service
@Slf4j
public class AuthService {

    @Autowired
    private AuthClient authClient;

    @Value("${client.applicationName}")
    private String applicationName;

    @Value("${client.auth.required-permission}")
    private String requiredPermission;

    @Value("${client.auth.token-expiration-seconds:3600}")
    private Integer tokenExpirationSeconds;

    public AuthResponse authenticateAuthorizer(String chapa, String password) {
        log.info("Tentativa de autenticação do autorizador | CHAPA: {}", chapa);

        try {
            AuthRequest request = AuthRequest.builder()
                    .chapa(chapa)
                    .password(password)
                    .applicationName(applicationName)
                    .build();

            AuthResponse response = authClient.authenticate(applicationName, request);

            if (response != null && response.getSuccess()) {
                log.info("Autorizador autenticado com sucesso | CHAPA: {} | Permissões: {}",
                        chapa, response.getPermissions());
            } else {
                log.warn("Falha na autenticação | CHAPA: {} | Motivo: {}",
                        chapa, response != null ? response.getErrorMessage() : "Resposta nula");
            }

            return response;

        } catch (Exception e) {
            log.error("Erro ao autenticar autorizador | CHAPA: {} | Erro: {}", chapa, e.getMessage(), e);
            return AuthResponse.builder()
                    .success(false)
                    .errorMessage("Erro de comunicação com o serviço de autenticação: " + e.getMessage())
                    .statusCode("AUTH_ERROR")
                    .build();
        }
    }

    public boolean hasExchangePermission(AuthResponse authResponse) {
        if (authResponse == null || authResponse.getPermissions() == null) {
            log.warn("Permissão negada: response nulo ou sem permissões");
            return false;
        }

        boolean hasPermission = authResponse.getPermissions().contains(requiredPermission);

        if (!hasPermission) {
            log.warn("Permissão '{}' ausente para autorizador CHAPA: {} | Permissões: {}",
                    requiredPermission, authResponse.getChapa(), authResponse.getPermissions());
        }

        return hasPermission;
    }

    public AuthResponse refreshAuthorizerToken(String token) {
        log.info("TOKEN_REFRESH | Timestamp: {}", ZonedDateTime.now());

        try {
            AuthResponse response = authClient.refreshToken(applicationName, token);

            if (response != null && response.getSuccess()) {
                log.info("TOKEN_REFRESH_SUCCESS | Timestamp: {}", ZonedDateTime.now());
            } else {
                log.warn("TOKEN_REFRESH_FAILED | Motivo: {} | Timestamp: {}",
                        response != null ? response.getErrorMessage() : "Resposta nula",
                        ZonedDateTime.now());
            }

            return response;

        } catch (Exception e) {
            log.error("TOKEN_REFRESH_ERROR | Erro: {} | Timestamp: {}", e.getMessage(), ZonedDateTime.now(), e);
            return AuthResponse.builder()
                    .success(false)
                    .errorMessage("Erro ao renovar token: " + e.getMessage())
                    .statusCode("TOKEN_REFRESH_ERROR")
                    .build();
        }
    }

    public AuthResponse validateAuthorizerToken(String token, String permission) {
        log.info("TOKEN_VALIDATE | Permissão: {} | Timestamp: {}", permission, ZonedDateTime.now());

        try {
            AuthResponse response = authClient.validatePermission(applicationName, token, permission);

            if (response != null && response.getSuccess()) {
                log.info("TOKEN_VALIDATE_SUCCESS | Permissão: {} | Timestamp: {}", permission, ZonedDateTime.now());
            } else {
                log.warn("TOKEN_VALIDATE_FAILED | Permissão: {} | Motivo: {} | Timestamp: {}",
                        permission,
                        response != null ? response.getErrorMessage() : "Resposta nula",
                        ZonedDateTime.now());
            }

            return response;

        } catch (Exception e) {
            log.error("TOKEN_VALIDATE_ERROR | Permissão: {} | Erro: {} | Timestamp: {}",
                    permission, e.getMessage(), ZonedDateTime.now(), e);
            return AuthResponse.builder()
                    .success(false)
                    .errorMessage("Erro ao validar token: " + e.getMessage())
                    .statusCode("TOKEN_VALIDATE_ERROR")
                    .build();
        }
    }
}
