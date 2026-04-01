package br.com.lojasrenner.isldevolution.request;

import lombok.*;

import java.io.Serializable;

@Getter
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String chapa;

    private String password;

    private String applicationName;
}
