package br.com.lojasrenner.isldevolution.enumerate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CollaboratorStatus {

    PICKING("PICKING", "PICKING"),
    PACKING("PACKING", "PACKING"),
    DONE("DONE", "DONE");

    private String code;
    private String description;

    public static CollaboratorStatus getEnum(String value) {
        for (CollaboratorStatus status : CollaboratorStatus.values()) {
            if (status.getCode().equals(value)) {
                return status;
            }
        }

        return null;
    }

}
