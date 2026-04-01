package br.com.lojasrenner.isldevolution.config.security;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({ "uid", "empresa", "loja", "scope" })
public class User {

    @JsonProperty
    private String uid;

    @JsonProperty(value = "empresa")
    private String company;

    @JsonProperty(value = "loja")
    private String store;

    @JsonProperty
    private String[] scope;

}