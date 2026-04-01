package br.com.lojasrenner.isldevolution.enumerate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OrderType {

    RESERVE("RESERVE", "RESERVE"),
    PURCHASE ("PURCHASE", "PURCHASE");

    private String code;
    private String description;

    public static OrderType getEnum(String value) {
        for (OrderType status : OrderType.values()) {
            if (status.getCode().equals(value)) {
                return status;
            }
        }

        return null;
    }
}