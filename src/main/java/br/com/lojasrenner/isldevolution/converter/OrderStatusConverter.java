package br.com.lojasrenner.isldevolution.converter;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import org.apache.commons.lang3.StringUtils;

import br.com.lojasrenner.isldevolution.enumerate.OrderStatus;

@Converter
public class OrderStatusConverter implements AttributeConverter<OrderStatus, String> {

    @Override
    public String convertToDatabaseColumn(OrderStatus attribute) {
        return attribute != null ? attribute.getCode() : null;
    }

    @Override
    public OrderStatus convertToEntityAttribute(String dbData) {
        return StringUtils.isNotBlank(dbData) ? OrderStatus.getEnum(dbData) : null;
    }
}