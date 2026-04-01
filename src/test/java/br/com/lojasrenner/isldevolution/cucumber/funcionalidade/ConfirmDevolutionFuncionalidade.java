package br.com.lojasrenner.isldevolution.cucumber.funcionalidade ;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import br.com.lojasrenner.isldevolution.cucumber.datatable.DataTable;
import br.com.lojasrenner.isldevolution.helper.jwt.OAuth2AuthenticationTestHelper;
import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionRequest;

@Component
public class ConfirmDevolutionFuncionalidade {

    @Autowired
    private MockMvc mockMvc;

    public ResultActions confirm(DataTable dataTable) throws Exception {
    	ConfirmDevolutionRequest addReserveOrderRequest = ConfirmDevolutionRequest.builder().build();
    	
        ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
        String requestJson = ow.writeValueAsString(addReserveOrderRequest);
    	
         return mockMvc.perform(post("/devolution")
                .with(authentication(OAuth2AuthenticationTestHelper.gerarOAuth2Authentication()))
                .header("collaboratorUid", dataTable.getCollaboratorUid())
                .header("storeCode", dataTable.getStoreCode())
                .header("company", dataTable.getCompany())
                .content(requestJson)
        		.header("Accept-Language", dataTable.getLocale())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON));
    }
}