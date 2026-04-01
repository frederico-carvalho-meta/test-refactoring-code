package br.com.lojasrenner.isldevolution.config;

import static com.google.common.collect.Lists.newArrayList;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.ApiKey;
import springfox.documentation.service.AuthorizationScope;
import springfox.documentation.service.SecurityReference;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spi.service.contexts.SecurityContext;
import springfox.documentation.spring.web.plugins.Docket;

@Configuration
public class SpringFoxConfig {

    @Bean
    public Docket customImplementation(
        @Value("${springfox.documentation.info.title}") String title,
        @Value("${springfox.documentation.info.version}") String version,
        @Value("${springfox.documentation.info.description}") String description,
        @Value("${springfox.documentation.base-package}") String basePackage) {
        return new Docket(DocumentationType.SWAGGER_2)
            .protocols(new HashSet<>(Arrays.asList("http", "https")))
            .apiInfo(apiInfo(title, description, version))
            .securitySchemes(newArrayList(apiKey()))
            .securityContexts(newArrayList(securityContext()))
            .directModelSubstitute(LocalDate.class, String.class)
            .useDefaultResponseMessages(false).select()
            .apis(RequestHandlerSelectors
                .basePackage(basePackage))
            .paths(PathSelectors.any()).build();
    }

    ApiInfo apiInfo(String title, String description, String version) {
        return new ApiInfoBuilder().title(title).description(description).version(version)
            .build();
    }

    ApiKey apiKey() {
        return new ApiKey("key", "Authorization", "header");
    }

    SecurityContext securityContext() {
        return SecurityContext.builder().securityReferences(defaultAuth())
            .forPaths(PathSelectors.any()).build();
    }

    List<SecurityReference> defaultAuth() {
        AuthorizationScope[] scopes = new AuthorizationScope[1];
        scopes[0] = new AuthorizationScope("ui", "ui");
        return newArrayList(new SecurityReference("key", scopes));
    }
}