package br.com.lojasrenner.isldevolution.helper.jwt;

import static java.util.UUID.randomUUID;
import static org.springframework.security.oauth2.provider.authentication.OAuth2AuthenticationDetails.ACCESS_TOKEN_TYPE;
import static org.springframework.security.oauth2.provider.authentication.OAuth2AuthenticationDetails.ACCESS_TOKEN_VALUE;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.security.oauth2.provider.OAuth2Request;
import org.springframework.security.oauth2.provider.authentication.OAuth2AuthenticationDetails;

public final class OAuth2AuthenticationTestHelper {

    private OAuth2AuthenticationTestHelper() {
    }

    public static OAuth2Authentication gerarOAuth2Authentication(Colaborador colaborador, List<String> scopes) {
        return gerarOAuth2Authentication(JwtTestHelper.umToken(colaborador, scopes), scopes);
    }

    public static OAuth2Authentication gerarOAuth2Authentication(List<String> scopes) {
        return gerarOAuth2Authentication(JwtTestHelper.umTokenQualquer(scopes), scopes);
    }

    public static OAuth2Authentication gerarOAuth2Authentication() {
        List<String> scopes = Arrays.asList("app", "order", "reserva", "estoque");
        return gerarOAuth2Authentication(JwtTestHelper.umTokenQualquer(scopes), scopes);
    }

    private static OAuth2Authentication gerarOAuth2Authentication(String accessToken, List<String> scopes) {
        final OAuth2Request request = new OAuth2Request(null, "oauth2-user-test", null, true, new HashSet<>(scopes), null, null, null, null);

        final HttpServletRequest httpServletRequest = new MockHttpServletRequest();
        httpServletRequest.setAttribute(ACCESS_TOKEN_VALUE, accessToken);
        httpServletRequest.setAttribute(ACCESS_TOKEN_TYPE, "Bearer");

        final OAuth2Authentication auth = new OAuth2Authentication(request, new TestingAuthenticationToken(randomUUID().toString(), null, new String[]{}));
        auth.setDetails(new OAuth2AuthenticationDetails(httpServletRequest));
        return auth;
    }
}