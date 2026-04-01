package br.com.lojasrenner.isldevolution.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;
import lombok.Setter;

@Configuration
@ConfigurationProperties(prefix = "truevue")
@Getter
@Setter
public class TrueVueProperties {

    private String endpoint;
    private String username;
    private String password;
    private String locationName;
    private String siteCode;
    private Integer timeoutSeconds = 30;
}
