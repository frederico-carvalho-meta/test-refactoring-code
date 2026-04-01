package br.com.lojasrenner.isldevolution.facade;

import br.com.lojasrenner.isldevolution.request.AuthRequest;
import br.com.lojasrenner.isldevolution.response.AuthResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@ConditionalOnProperty(value = "app.feignclient.enable", havingValue = "true", matchIfMissing = true)
@FeignClient(url = "${client.auth.service-uri}", name = "auth-client")
public interface AuthClient {

    /**
     * Autentica o autorizador via isl-auth → LWS
     * POST /signin
     *
     * O isl-auth intermedia a autenticação, normaliza permissões
     * e emite token de sessão para o App.
     */
    @PostMapping("/signin")
    AuthResponse authenticate(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestBody AuthRequest request);

    /**
     * Valida se token possui a permissão necessária
     * GET /permissions/validate
     */
    @GetMapping("/permissions/validate")
    AuthResponse validatePermission(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("Authorization") String token,
            @RequestParam("permission") String permission);

    /**
     * Renova token de sessão do autorizador
     * POST /token/refresh
     */
    @PostMapping("/token/refresh")
    AuthResponse refreshToken(
            @RequestHeader("X-Application-Name") String applicationName,
            @RequestHeader("Authorization") String token);
}
