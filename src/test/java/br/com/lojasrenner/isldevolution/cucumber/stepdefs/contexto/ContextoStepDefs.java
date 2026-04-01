package br.com.lojasrenner.isldevolution.cucumber.stepdefs.contexto;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import br.com.lojasrenner.isldevolution.cucumber.datatable.OrderDataTable;
import br.com.lojasrenner.isldevolution.cucumber.datatable.StoreDataTable;
import br.com.lojasrenner.isldevolution.cucumber.funcionalidade.OrderContexto;
import br.com.lojasrenner.isldevolution.cucumber.funcionalidade.StoreContexto;
import br.com.lojasrenner.isldevolution.cucumber.stepdefs.StepDefs;
import cucumber.api.java.pt.Dado;
import cucumber.api.java.pt.E;

public class ContextoStepDefs extends StepDefs {

    @Autowired
    private StoreContexto storeContexto;

    @Autowired
    private OrderContexto orderContexto;
    
    @Dado("^que existam as stores cadastradas$")
    public void queExistamAsStoresCadastradas(List<StoreDataTable> storeDataTableList) {
        storeContexto.cadastrar(storeDataTableList);
    }

    @E("^que existam as orders cadastradas$")
	public void queExistamAsOrdersCadastradas(List<OrderDataTable> orderDataTableList) throws Throwable {
        orderContexto.cadastrar(orderDataTableList);
	}
}