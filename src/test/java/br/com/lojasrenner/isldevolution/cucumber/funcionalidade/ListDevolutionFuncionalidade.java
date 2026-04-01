package br.com.lojasrenner.isldevolution.cucumber.funcionalidade ;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import br.com.lojasrenner.isldevolution.cucumber.datatable.DataTable;
import br.com.lojasrenner.isldevolution.helper.jwt.OAuth2AuthenticationTestHelper;

@Component
public class ListDevolutionFuncionalidade {

    @Autowired
    private MockMvc mockMvc;

    public ResultActions find(DataTable dataTable) throws Exception {
         return mockMvc.perform(get("/devolution")
                .with(authentication(OAuth2AuthenticationTestHelper.gerarOAuth2Authentication()))
                .header("collaboratorUid", dataTable.getCollaboratorUid())
                .header("storeCode", dataTable.getStoreCode())
                .header("company", dataTable.getCompany())
        		.header("Accept-Language", dataTable.getLocale())
        		.param("page", dataTable.getPage())
        		.param("size", dataTable.getSize())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON));
    }
}