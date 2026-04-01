package br.com.lojasrenner.isldevolution.enumerate;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@AllArgsConstructor
@Getter
public enum Company {

    RENNER("RENNER","001"),
    CAMICADO("CAMICADO","002"),
    YOUCOM("YOUCOM","003"),
    REALIZE("REALIZE","005"),
    RENNER_UY("RENNER_UY","011");

    private String name, code;

    public static Company getEnum(String value) {
        return Arrays.stream(Company.values())
                .filter(company -> company.getName().equals(value)|| company.getCode().equals(value))
                .findAny()
                .orElse(null);
    }
}
