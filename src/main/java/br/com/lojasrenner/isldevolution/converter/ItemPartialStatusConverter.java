package br.com.lojasrenner.isldevolution.converter;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.apache.commons.lang3.StringUtils;

import br.com.lojasrenner.isldevolution.enumerate.ItemPartialStatus;

@Converter
public class ItemPartialStatusConverter implements AttributeConverter<ItemPartialStatus, String> {

    @Override
    public String convertToDatabaseColumn(ItemPartialStatus attribute) {
        return attribute != null ? attribute.getCode() : null;
    }

    @Override
    public ItemPartialStatus convertToEntityAttribute(String dbData) {
        return StringUtils.isNotBlank(dbData) ? ItemPartialStatus.getEnum(dbData) : null;
    }
}