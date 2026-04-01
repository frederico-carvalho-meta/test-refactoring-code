package br.com.lojasrenner.isldevolution.enumerate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ItemPartialStatus {

    PICK_PENDING("PICK_PENDING", "PICK_PENDING"),
    PICK_FOUND("PICK_FOUND", "PICK_FOUND"),
    PICK_NOT_FOUND("PICK_NOT_FOUND", "PICK_NOT_FOUND"),

    PACK_PENDING("PACK_PENDING", "PACK_PENDING"),
    PACK_FOUND("PACK_FOUND", "PACK_FOUND"),
    PACK_NOT_FOUND("PACK_NOT_FOUND", "PACK_NOT_FOUND"),

    EXPIRED("EXPIRED", "EXPIRED"),

    TAKEN("TAKEN", "TAKEN"),

    RETURNED_FOUND("RETURNED_FOUND", "RETURNED_FOUND"),
    RETURNED_NOT_FOUND("RETURNED_NOT_FOUND", "RETURNED_NOT_FOUND"),

    PEND_PENDING("PEND_PENDING", "PEND_PENDING"),
    PEND_SHIPPING("PEND_SHIPPING", "PEND_SHIPPING"),
    PEND_FOUND("PEND_FOUND", "PEND_FOUND"),
    PEND_NOT_FOUND("PEND_NOT_FOUND", "PEND_NOT_FOUND");

    private String code;
    private String description;

    public static ItemPartialStatus getEnum(String value) {
        for (ItemPartialStatus status : ItemPartialStatus.values()) {
            if (status.getCode().equals(value)) {
                return status;
            }
        }

        return null;
    }
}
