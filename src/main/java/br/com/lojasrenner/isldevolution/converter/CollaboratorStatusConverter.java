package br.com.lojasrenner.isldevolution.converter;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.apache.commons.lang3.StringUtils;

import br.com.lojasrenner.isldevolution.enumerate.CollaboratorStatus;

@Converter
public class CollaboratorStatusConverter implements AttributeConverter<CollaboratorStatus, String> {

    @Override
    public String convertToDatabaseColumn(CollaboratorStatus attribute) {
        return attribute != null ? attribute.getCode() : null;
    }

    @Override
    public CollaboratorStatus convertToEntityAttribute(String dbData) {
        return StringUtils.isNotBlank(dbData) ? CollaboratorStatus.getEnum(dbData) : null;
    }
}