package br.com.lojasrenner.isldevolution.cucumber.verificador;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.ResultActions;

@Component
public class ListDevolutionVerificador {

    public void verificar(ResultActions retorno) throws Exception {
        retorno.andExpect(status().is2xxSuccessful());
    }

    public void verificarError(ResultActions retorno) throws Exception {
    	retorno.andExpect(status().is5xxServerError());
    }
}