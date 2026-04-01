package br.com.lojasrenner.isldevolution.converter;

import javax.persistence.AttributeConverter;

import org.apache.commons.lang3.StringUtils;

import br.com.lojasrenner.isldevolution.enumerate.CollaboratorProcessStage;

public class CollaboratorProcessStageConverter implements AttributeConverter<CollaboratorProcessStage, String> {

    @Override
    public String convertToDatabaseColumn(CollaboratorProcessStage attribute) {
        return attribute != null ? attribute.getCode() : null;
    }

    @Override
    public CollaboratorProcessStage convertToEntityAttribute(String dbData) {
        return StringUtils.isNotBlank(dbData) ? CollaboratorProcessStage.getEnum(dbData) : null;
    }
}