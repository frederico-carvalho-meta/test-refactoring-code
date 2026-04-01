package br.com.lojasrenner.isldevolution.helper.jwt;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Colaborador implements Serializable {

	private static final long serialVersionUID = 1477936413088659154L;

	private String uid;
    private String nome;
    private String empresa;
    private String loja;
    private String estado;
}