package br.com.lojasrenner.isldevolution.enumerate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DeliveryType {
    STORE("STORE", "STORE", DeliveryType.STANDARD),
    STORE_EXPRESS("STORE_EXPRESS","STORE_EXPRESS", DeliveryType.EXPRESS),
    SHIPPING_CONSUMER("SHIPPING_CONSUMER", "SHIPPING_CONSUMER", DeliveryType.STANDARD),
    SHIPPING_CONSUMER_EXPRESS("SHIPPING_CONSUMER_EXPRESS","SHIPPING_CONSUMER_EXPRESS", DeliveryType.EXPRESS),
    SHIPPING_STORE("SHIPPING_STORE", "SHIPPING_STORE", DeliveryType.STANDARD);

    private String code;
    private String description;
    private String label;

    public static final String STANDARD = "NORMAL";
    public static final String EXPRESS = "EXPRESSO";

    public static DeliveryType getEnum(String value) {
        for (DeliveryType status : DeliveryType.values()) {
            if (status.getCode().equals(value)) {
                return status;
            }
        }

        return null;
    }
}