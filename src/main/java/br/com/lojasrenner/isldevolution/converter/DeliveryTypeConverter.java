package br.com.lojasrenner.isldevolution.converter;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.apache.commons.lang3.StringUtils;

import br.com.lojasrenner.isldevolution.enumerate.DeliveryType;

@Converter
public class DeliveryTypeConverter implements AttributeConverter<DeliveryType, String> {

    @Override
    public String convertToDatabaseColumn(DeliveryType attribute) {
        return attribute != null ? attribute.getCode() : null;
    }

    @Override
    public DeliveryType convertToEntityAttribute(String dbData) {
        return StringUtils.isNotBlank(dbData) ? DeliveryType.getEnum(dbData) : null;
    }
}