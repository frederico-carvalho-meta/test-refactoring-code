package br.com.lojasrenner.isldevolution.cucumber.datatable;

import java.io.Serializable;

import org.springframework.test.web.servlet.ResultActions;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransicaoDataTable implements Serializable {

	private static final long serialVersionUID = 6498338426075273772L;
	private ResultActions retorno;
    private Exception excecaoRetornada;
}