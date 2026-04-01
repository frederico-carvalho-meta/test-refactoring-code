package br.com.lojasrenner.isldevolution.response;

import lombok.*;

import java.io.Serializable;
import java.util.List;

@Builder
@Getter
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private Boolean success;

    private String token;

    private List<String> permissions;

    private String collaboratorName;

    private String chapa;

    private String errorMessage;

    private String statusCode;
}
