package br.com.lojasrenner.isldevolution.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import br.com.lojasrenner.isldevolution.config.TrueVueProperties;
import br.com.lojasrenner.isldevolution.exception.ServerErrorException;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class TrueVueServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private RestTemplateBuilder restTemplateBuilder;

    @Mock
    private TrueVueProperties properties;

    private TrueVueService trueVueService;

    @BeforeEach
    public void setUp() {
        when(properties.getEndpoint()).thenReturn("https://truevue-test.com/api");
        when(properties.getUsername()).thenReturn("testuser");
        when(properties.getPassword()).thenReturn("testpass");
        when(properties.getLocationName()).thenReturn("Area de Vendas");
        when(properties.getSiteCode()).thenReturn("013");
        when(properties.getTimeoutSeconds()).thenReturn(30);

        when(restTemplateBuilder.setConnectTimeout(any())).thenReturn(restTemplateBuilder);
        when(restTemplateBuilder.setReadTimeout(any())).thenReturn(restTemplateBuilder);
        when(restTemplateBuilder.build()).thenReturn(restTemplate);

        trueVueService = new TrueVueService(restTemplateBuilder, properties);
    }

    @Test
    public void testUpdateItemLocation_Success() {
        List<String> epcs = Arrays.asList("EPC001", "EPC002", "EPC003");
        ResponseEntity<String> response = new ResponseEntity<>(
            "<?xml version=\"1.0\"?><soap:Envelope><soap:Body><UpdateItemLocationResponse><Result>Success</Result></UpdateItemLocationResponse></soap:Body></soap:Envelope>",
            HttpStatus.OK
        );

        when(restTemplate.postForEntity(
            anyString(),
            any(HttpEntity.class),
            eq(String.class)
        )).thenReturn(response);

        String result = trueVueService.updateItemLocation(epcs, "013");
        assertNotNull(result);
        assertTrue(result.contains("Atualização de"));
        assertTrue(result.contains("3 EPCs"));
        assertTrue(result.contains("concluída com sucesso"));
        verify(restTemplate, times(1)).postForEntity(
            anyString(),
            any(HttpEntity.class),
            eq(String.class)
        );
    }

    @Test
    public void testUpdateItemLocation_EmptyList() {
        List<String> epcs = Collections.emptyList();

        String result = trueVueService.updateItemLocation(epcs, "013");
        assertEquals("Nenhum EPC fornecido para atualização", result);
        verify(restTemplate, times(0)).postForEntity(
            anyString(),
            any(HttpEntity.class),
            eq(String.class)
        );
    }

    @Test
    public void testUpdateItemLocation_NullList() {
        String result = trueVueService.updateItemLocation(null, "013");
        assertEquals("Nenhum EPC fornecido para atualização", result);
        verify(restTemplate, times(0)).postForEntity(
            anyString(),
            any(HttpEntity.class),
            eq(String.class)
        );
    }

    @Test
    public void testUpdateItemLocation_RestClientException() {
        List<String> epcs = Arrays.asList("EPC001", "EPC002");

        when(restTemplate.postForEntity(
            anyString(),
            any(HttpEntity.class),
            eq(String.class)
        )).thenThrow(new RestClientException("Connection timeout"));

        ServerErrorException exception = assertThrows(
            ServerErrorException.class,
            () -> trueVueService.updateItemLocation(epcs, "013")
        );

        assertTrue(exception.getMessage().contains("Erro ao atualizar localização no TrueVUE"));
    }

    @Test
    public void testUpdateItemLocation_SOAPFault() {
        List<String> epcs = Arrays.asList("EPC001");
        ResponseEntity<String> response = new ResponseEntity<>(
            "<?xml version=\"1.0\"?><soap:Envelope><soap:Body><soap:Fault><faultcode>Client</faultcode><faultstring>Invalid credentials</faultstring></soap:Fault></soap:Body></soap:Envelope>",
            HttpStatus.OK
        );

        when(restTemplate.postForEntity(
            anyString(),
            any(HttpEntity.class),
            eq(String.class)
        )).thenReturn(response);

        ServerErrorException exception = assertThrows(
            ServerErrorException.class,
            () -> trueVueService.updateItemLocation(epcs, "013")
        );

        assertTrue(exception.getMessage().contains("Erro ao atualizar localização no TrueVUE"));
    }

    @Test
    public void testXmlRequestContainsEpcs() {
        List<String> epcs = Arrays.asList("EPC001", "EPC002");
        ArgumentCaptor<HttpEntity> captor = ArgumentCaptor.forClass(HttpEntity.class);

        ResponseEntity<String> response = new ResponseEntity<>(
            "<?xml version=\"1.0\"?><soap:Envelope><soap:Body><UpdateItemLocationResponse><Result>Success</Result></UpdateItemLocationResponse></soap:Body></soap:Envelope>",
            HttpStatus.OK
        );

        when(restTemplate.postForEntity(
            anyString(),
            captor.capture(),
            eq(String.class)
        )).thenReturn(response);

        trueVueService.updateItemLocation(epcs, "013");

        String xmlBody = (String) captor.getValue().getBody();
        assertNotNull(xmlBody);
        assertTrue(xmlBody.contains("<urn:TagId>EPC001</urn:TagId>"));
        assertTrue(xmlBody.contains("<urn:TagId>EPC002</urn:TagId>"));
        assertTrue(xmlBody.contains("<urn:UpdateItemLocationRequest>"));
        assertTrue(xmlBody.contains("<urn:LocationName>Area de Vendas</urn:LocationName>"));
        assertTrue(xmlBody.contains("<urn:SiteCode>013</urn:SiteCode>"));
        assertTrue(xmlBody.contains("<urn:TagFormat>RAW_BYTES</urn:TagFormat>"));
        assertTrue(xmlBody.contains("<wsse:Security"));
        assertTrue(xmlBody.contains("<wsse:Username>testuser</wsse:Username>"));
    }

    @Test
    public void testXmlEscaping() {
        List<String> epcs = Arrays.asList("EPC<>&\"'001");
        ArgumentCaptor<HttpEntity> captor = ArgumentCaptor.forClass(HttpEntity.class);

        ResponseEntity<String> response = new ResponseEntity<>(
            "<?xml version=\"1.0\"?><soap:Envelope><soap:Body><UpdateItemLocationResponse><Result>Success</Result></UpdateItemLocationResponse></soap:Body></soap:Envelope>",
            HttpStatus.OK
        );

        when(restTemplate.postForEntity(
            anyString(),
            captor.capture(),
            eq(String.class)
        )).thenReturn(response);

        trueVueService.updateItemLocation(epcs, "999");

        String xmlBody = (String) captor.getValue().getBody();
        assertNotNull(xmlBody);
        assertTrue(xmlBody.contains("&lt;"));
        assertTrue(xmlBody.contains("&gt;"));
        assertTrue(xmlBody.contains("&amp;"));
        assertTrue(xmlBody.contains("&quot;"));
        assertTrue(xmlBody.contains("&apos;"));
    }
}
