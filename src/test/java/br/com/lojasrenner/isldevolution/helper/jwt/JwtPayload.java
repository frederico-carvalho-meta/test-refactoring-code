package br.com.lojasrenner.isldevolution.helper.jwt;

import java.io.Serializable;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JwtPayload implements Serializable {

	private static final long serialVersionUID = 7395656892913426752L;

	private Colaborador colaborador;
    private String uid;
    private String user_name;
    private List<String> scope;
    private String loja;
    private String empresa;
    private String client_id;
    private long exp;
    private String jti;
}