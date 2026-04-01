package br.com.lojasrenner.isldevolution.cucumber.stepdefs.cargopackingprint;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import br.com.lojasrenner.isldevolution.cucumber.datatable.DataTable;
import br.com.lojasrenner.isldevolution.cucumber.datatable.FindInvoicedOrderOmsResponseDataTable;
import br.com.lojasrenner.isldevolution.cucumber.funcionalidade.ListDevolutionFuncionalidade;
import br.com.lojasrenner.isldevolution.cucumber.stepdefs.StepDefs;
import br.com.lojasrenner.isldevolution.cucumber.stub.OMSAdapterClientStub;
import br.com.lojasrenner.isldevolution.cucumber.stub.RetireNaLojaClientStub;
import br.com.lojasrenner.isldevolution.cucumber.verificador.ListDevolutionVerificador;
import cucumber.api.java.Before;
import cucumber.api.java.pt.Dado;
import cucumber.api.java.pt.E;
import cucumber.api.java.pt.Entao;
import cucumber.api.java.pt.Quando;

public class ListDevolutionStepDefs extends StepDefs {

    @Autowired
    private ListDevolutionFuncionalidade funcionalidade;

    @Autowired
    private ListDevolutionVerificador verificador;

    @Before
    public void inicializarContexto() throws Exception {
        super.inicializarContexto();
    }

    @Dado("^que existam as Devoluções cadastradas no OMS$")
	public void queExistamAsDevilucoesCadastradasNoOMS(List<FindInvoicedOrderOmsResponseDataTable> dataTable) throws Throwable {
    	OMSAdapterClientStub.cadastrarFindOrdersDevolutionResponse(dataTable);
	}
    
    @E("^que existam as Devoluções cadastradas no Retire na Loja$")
	public void queExistamAsDevilucoesCadastradasNoRetireNaLoja(List<FindInvoicedOrderOmsResponseDataTable> dataTable) throws Throwable {
		RetireNaLojaClientStub.cadastrarFindOrdersDevolutionResponse(dataTable);
	}
    
	@Quando("^listar devoluções$")
	public void listarDevolucoes(List<DataTable> dataTable) throws Throwable {
		transicaoDataTable.setRetorno(funcionalidade.find(dataTable.get(0)));
	}

	@Entao("^deve receber os itens$")
	public void deveReceberOsItens() throws Throwable {
		verificador.verificar(transicaoDataTable.getRetorno());
	}

	@Entao("^deve receber erro do servidor$")
	public void deveReceberErroDoServidor() throws Throwable {
		verificador.verificar(transicaoDataTable.getRetorno());
	}
}