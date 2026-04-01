package br.com.lojasrenner.isldevolution.cucumber.stepdefs.cargopackingprint;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import br.com.lojasrenner.isldevolution.cucumber.datatable.DataTable;
import br.com.lojasrenner.isldevolution.cucumber.funcionalidade.ConfirmDevolutionFuncionalidade;
import br.com.lojasrenner.isldevolution.cucumber.stepdefs.StepDefs;
import cucumber.api.java.Before;
import cucumber.api.java.pt.Quando;

public class ConfirmDevolutionStepDefs extends StepDefs {

    @Autowired
    private ConfirmDevolutionFuncionalidade funcionalidade;

    @Before
    public void inicializarContexto() throws Exception {
        super.inicializarContexto();
    }

	@Quando("^confirmar devoluções$")
	public void confirmarDevoluções(List<DataTable> dataTable) throws Throwable {
		transicaoDataTable.setRetorno(funcionalidade.confirm(dataTable.get(0)));
	}
}