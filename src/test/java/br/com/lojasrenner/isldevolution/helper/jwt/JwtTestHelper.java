package br.com.lojasrenner.isldevolution.helper.jwt;

import static io.jsonwebtoken.SignatureAlgorithm.HS256;

import java.security.Key;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import javax.crypto.spec.SecretKeySpec;
import javax.xml.bind.DatatypeConverter;

import org.codehaus.jackson.map.ObjectMapper;

import io.jsonwebtoken.Jwts;

public final class JwtTestHelper {

    private JwtTestHelper() {
    }

    private static final String TEST_SECRET_KEY = "oeRaYY7Wo24sDqKSX3IM9ASGmdGPmkTd9jo1QTy4b7P9Ze5_9hKolVX8xNrQDcNRfVEdTZNOuOyqEGhXEbdJI-ZQ19k_o9MI0y3eZN2lp9jow55FfXMiINEdt1XR85VipRLSOkT6kSpzs2x-jbLDiz9iFVzkd81YKxMgPA7VfZeQUm4n-mOmnWMaVX30zGFU4L3oPBctYKkl4dYfqYWqRNfrgPJVi5DGFjywgxx0ASEiJHtV72paI3fDR2XwlSkyhhmY-ICjCRmsJN4fX1pdoL8a18-aQrvyu4j0Os6dVPYIoPvvY0SAZtWYKHfM15g7A3HD4cVREf9cUsprCRK93w";

    public static String umToken(Colaborador colaborador, List<String> scopes) {
        JwtPayload jwtPayload = JwtPayload.builder()
                .colaborador(colaborador)
                .uid(colaborador.getUid())
                .user_name(colaborador.getUid())
                .scope(scopes)
                .empresa(colaborador.getEmpresa())
                .loja(colaborador.getLoja())
                .client_id("oauth2-user-test")
                .exp(System.currentTimeMillis() + 800000)
                .jti(UUID.randomUUID().toString())
                .build();

        return createJWT(jwtPayload);
    }

    public static String umTokenQualquer(List<String> scopes) {
        Colaborador colaborador = Colaborador.builder()
                .uid("944969")
                .nome("Marcelo Quadrelli Pinheiro")
                .empresa("1")
                .loja("15")
                .estado(null)
                .build();
        return umToken(colaborador, scopes);
    }

    public static String umTokenQualquer() {
        Colaborador colaborador = Colaborador.builder()
                .uid("944969")
                .nome("Marcelo Quadrelli Pinheiro")
                .empresa("1")
                .loja("15")
                .estado(null)
                .build();
        return umToken(colaborador, Arrays.asList("app", "order", "reserva", "estoque"));
    }

    public static String createJWT(JwtPayload jwtPayload) {
        try {
            byte[] apiKeySecretBytes = DatatypeConverter.parseBase64Binary(TEST_SECRET_KEY);
            Key signingKey = new SecretKeySpec(apiKeySecretBytes, HS256.getJcaName());

            String payload = new ObjectMapper().writeValueAsString(jwtPayload);

            return Jwts.builder()
                    .setPayload(payload)
                    .signWith(HS256, signingKey)
                    .compact();
        } catch (Exception excecao) {
            throw new RuntimeException("Erro ao criar Token JWT", excecao);
        }
    }
}