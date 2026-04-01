package br.com.lojasrenner.isldevolution.enumerate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CollaboratorProcessStage {
    ERROR("ERROR", "ERROR"),
    PROCESSING("PROCESSING", "PROCESSING");

    private String code;
    private String description;

    public static CollaboratorProcessStage getEnum(String value) {
        for (CollaboratorProcessStage status : CollaboratorProcessStage.values()) {
            if (status.getCode().equals(value)) {
                return status;
            }
        }

        return null;
    }
}