package br.com.lojasrenner.isldevolution.service;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import br.com.lojasrenner.isldevolution.config.TrueVueProperties;
import br.com.lojasrenner.isldevolution.enumerate.ErrorType;
import br.com.lojasrenner.isldevolution.exception.ServerErrorException;
import lombok.extern.slf4j.Slf4j;
import br.com.lojasrenner.isldevolution.facade.TrueVueClient;
import br.com.lojasrenner.isldevolution.request.TrueVueReactivationRequest;
import br.com.lojasrenner.isldevolution.response.TrueVueReactivationResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class TrueVueService {

    @Autowired
    private TrueVueClient trueVueClient;

    @Value("${client.applicationName}")
    private String applicationName;

    private static final String SOAP_NAMESPACE_SOAPENV = "http://schemas.xmlsoap.org/soap/envelope/";
    private static final String SOAP_NAMESPACE_URN = "urn:vuetechnology:dm:xsd";
    private static final String WSSE_NAMESPACE = "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd";
    private static final String WSU_NAMESPACE = "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    private final RestTemplate restTemplate;
    private final TrueVueProperties properties;

    @Autowired
    public TrueVueService(RestTemplateBuilder restTemplateBuilder, TrueVueProperties properties) {
        this.properties = properties;
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(java.time.Duration.ofSeconds(properties.getTimeoutSeconds()))
                .setReadTimeout(java.time.Duration.ofSeconds(properties.getTimeoutSeconds()))
                .build();
    }

    public String updateItemLocation(List<String> epcs, String siteCode) {
        if (epcs == null || epcs.isEmpty()) {
            log.warn("Lista de EPCs vazia ou nula recebida");
            return "Nenhum EPC fornecido para atualização";
        }

        log.info("Iniciando atualização de {} EPCs no TrueVUE para loja {}", epcs.size(), siteCode);

        try {
            processRequest(epcs, siteCode);
            String result = String.format("Atualização de %d EPCs concluída com sucesso para loja %s", epcs.size(), siteCode);
            log.info(result);
            return result;
        } catch (Exception e) {
            log.error("Erro ao atualizar localização no TrueVUE: {}", e.getMessage(), e);
            throw new ServerErrorException(
                "Erro ao atualizar localização no TrueVUE: " + e.getMessage(),
                ErrorType.INTERNAL_ERROR,
                e
            );
        }
    }

    private void processRequest(List<String> epcs, String siteCode) {
        try {
            String xmlRequest = buildXmlRequest(epcs, siteCode);
            
            log.debug("Request SOAP para TrueVUE:\n{}", xmlRequest);

            HttpHeaders headers = createHeaders();
            HttpEntity<String> request = new HttpEntity<>(xmlRequest, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                properties.getEndpoint(),
                request,
                String.class
            );

            log.debug("Response SOAP do TrueVUE (Status: {}):\n{}", 
                response.getStatusCode(), response.getBody());

            if (response.getStatusCode() != HttpStatus.OK) {
                throw new ServerErrorException(
                    String.format("TrueVUE retornou status HTTP %s", response.getStatusCode()),
                    ErrorType.INTERNAL_ERROR,
                    null
                );
            }

            // Verifica se há erro na resposta SOAP
            String responseBody = response.getBody();
            if (responseBody != null && (responseBody.contains("faultcode") || responseBody.contains("Fault"))) {
                log.error("SOAP Fault recebido: {}", responseBody);
                throw new ServerErrorException(
                    "TrueVUE retornou um SOAP Fault na resposta",
                    ErrorType.INTERNAL_ERROR,
                    null
                );
            }

        } catch (RestClientException e) {
            log.error("Erro de comunicação com TrueVUE: {}", e.getMessage(), e);
            throw new ServerErrorException(
                "Erro ao comunicar com o webservice TrueVUE: " + e.getMessage(),
                ErrorType.INTERNAL_ERROR,
                e
            );
        }
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "xml", StandardCharsets.UTF_8));
        headers.add("SOAPAction", "UpdateItemLocation");
        return headers;
    }

    private String buildXmlRequest(List<String> epcs, String siteCode) {
        String currentDateTime = OffsetDateTime.now().format(DATE_FORMATTER);
        String securityHeader = buildSecurityHeader();
        String itemLocationXml = buildItemLocationXml(epcs, currentDateTime, siteCode);

        return String.format(
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
            "<soapenv:Envelope " +
            "xmlns:soapenv=\"%s\" " +
            "xmlns:urn=\"%s\">" +
            "<soapenv:Header>%s</soapenv:Header>" +
            "<soapenv:Body>" +
            "<urn:UpdateItemLocationRequest>" +
            "<urn:UpdateTime>%s</urn:UpdateTime>" +
            "<urn:ItemLocations>%s</urn:ItemLocations>" +
            "</urn:UpdateItemLocationRequest>" +
            "</soapenv:Body>" +
            "</soapenv:Envelope>",
            SOAP_NAMESPACE_SOAPENV,
            SOAP_NAMESPACE_URN,
            securityHeader,
            currentDateTime,
            itemLocationXml
        );
    }

    private String buildSecurityHeader() {
        String created = OffsetDateTime.now().format(DATE_FORMATTER);

        return String.format(
            "<wsse:Security xmlns:wsse=\"%s\" xmlns:wsu=\"%s\">" +
            "<wsse:UsernameToken wsu:Id=\"UsernameToken-1\">" +
            "<wsse:Username>%s</wsse:Username>" +
            "<wsse:Password Type=\"http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-username-token-profile-1.0#PasswordText\">%s</wsse:Password>" +
            "<wsu:Created>%s</wsu:Created>" +
            "</wsse:UsernameToken>" +
            "</wsse:Security>",
            WSSE_NAMESPACE,
            WSU_NAMESPACE,
            properties.getUsername(),
            properties.getPassword(),
            created
        );
    }

    private String buildItemLocationXml(List<String> epcs, String readTime, String siteCode) {
        String tagsXml = buildTagsXml(epcs, readTime);
        
        return String.format(
            "<urn:ItemLocation>" +
            "<urn:Location>" +
            "<urn:Name>" +
            "<urn:LocationName>%s</urn:LocationName>" +
            "<urn:SiteCode>%s</urn:SiteCode>" +
            "</urn:Name>" +
            "</urn:Location>" +
            "<urn:Items>" +
            "<urn:Add>" +
            "<urn:RfidTags>" +
            "<urn:TagFormat>RAW_BYTES</urn:TagFormat>" +
            "<urn:Tags>%s</urn:Tags>" +
            "</urn:RfidTags>" +
            "</urn:Add>" +
            "</urn:Items>" +
            "</urn:ItemLocation>",
            escapeXml(properties.getLocationName()),
            escapeXml(siteCode),
            tagsXml
        );
    }

    private String buildTagsXml(List<String> epcs, String readTime) {
        StringBuilder tagsBuilder = new StringBuilder();

        for (String epc : epcs) {
            if (epc != null && !epc.trim().isEmpty()) {
                tagsBuilder.append(String.format(
                    "<urn:Tag>" +
                    "<urn:TagId>%s</urn:TagId>" +
                    "<urn:ReadTime>%s</urn:ReadTime>" +
                    "</urn:Tag>",
                    escapeXml(epc.trim()),
                    readTime
                ));
            }
        }

        return tagsBuilder.toString();
    }

    private String escapeXml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&apos;");
    }


    public TrueVueReactivationResponse reactivateProductAlarm(
            TrueVueReactivationRequest request, String companyId, String collaboratorUid) {

        log.info("Reativando alarme RFID | EPC: {} | Pedido: {} | Origem: {} | Colaborador: {}",
                request.getEpc(), request.getOrderCode(), request.getSource(), collaboratorUid);

        try {
            TrueVueReactivationResponse response = trueVueClient.reactivateAlarm(
                    applicationName, collaboratorUid, companyId, request);

            if (response != null && response.getSuccess()) {
                log.info("Alarme reativado com sucesso | EPC: {} | Pedido: {}",
                        request.getEpc(), request.getOrderCode());
            } else {
                log.warn("Falha na reativação | EPC: {} | Erro: {}",
                        request.getEpc(), response != null ? response.getErrorMessage() : "Resposta nula");
            }

            return response;

        } catch (Exception e) {
            log.error("Erro ao reativar alarme RFID | EPC: {} | Pedido: {} | Erro: {}",
                    request.getEpc(), request.getOrderCode(), e.getMessage(), e);
            return TrueVueReactivationResponse.builder()
                    .epc(request.getEpc())
                    .success(false)
                    .errorMessage(e.getMessage())
                    .traceId(request.getTraceId())
                    .build();
        }
    }

    public List<TrueVueReactivationResponse> reactivateAllProducts(
            List<TrueVueReactivationRequest> items, String companyId, String collaboratorUid) {

        log.info("Reativando {} produtos em lote | Colaborador: {}", items.size(), collaboratorUid);

        List<TrueVueReactivationResponse> results = new ArrayList<>();

        for (TrueVueReactivationRequest item : items) {
            TrueVueReactivationResponse result = reactivateProductAlarm(item, companyId, collaboratorUid);
            results.add(result);
        }

        long successCount = results.stream().filter(r -> r.getSuccess() != null && r.getSuccess()).count();
        long failCount = results.size() - successCount;

        log.info("Reativação em lote concluída | Total: {} | Sucesso: {} | Falha: {}",
                results.size(), successCount, failCount);

        return results;
    }

    public boolean validateEpc(String epc, String companyId, Long orderId) {
        try {
            TrueVueReactivationResponse response = trueVueClient.validateEpc(
                    applicationName, companyId, epc, orderId);
            return response != null && response.getSuccess();
        } catch (Exception e) {
            log.warn("Erro ao validar EPC {}: {}", epc, e.getMessage());
            return false;
        }
    }

}
