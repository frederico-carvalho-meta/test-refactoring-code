package br.com.lojasrenner.isldevolution.cucumber.stepdefs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.web.WebAppConfiguration;

import br.com.lojasrenner.isldevolution.IslDevolutionApplication;
import br.com.lojasrenner.isldevolution.cucumber.stub.config.DevolutionConfigTest;
import br.com.lojasrenner.isldevolution.cucumber.configurador.ConfiguradorAmbiente;
import br.com.lojasrenner.isldevolution.cucumber.datatable.TransicaoDataTable;

@WebAppConfiguration
@SpringBootTest(classes = IslDevolutionApplication.class)
@AutoConfigureMockMvc(printOnlyOnFailure = false)
@ContextConfiguration(classes = {IslDevolutionApplication.class, DevolutionConfigTest.class})
@ActiveProfiles("test")
@TestPropertySource(properties = "app.feignclient.enable=false")
public class StepDefs {

    protected static TransicaoDataTable transicaoDataTable = TransicaoDataTable.builder().build();

    @Autowired
    private ConfiguradorAmbiente configuradorAmbiente;

    public void inicializarContexto() throws Exception {
        configuradorAmbiente.configurarAmbiente();
        transicaoDataTable = TransicaoDataTable.builder().build();
    }
}