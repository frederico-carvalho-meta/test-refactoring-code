package br.com.lojasrenner.isldevolution.validator;

import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import br.com.lojasrenner.isldevolution.enumerate.ErrorType;
import br.com.lojasrenner.isldevolution.enumerate.Message;
import br.com.lojasrenner.isldevolution.exception.ClientErrorException;
import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionRequest;
import br.com.lojasrenner.isldevolution.service.MessageService;

@Component
public class ConfirmDevolutionValidator {

    @Autowired
    private MessageService messageService;

    public void validate(String collaboratorUid, Long storeCode, String locale, String company, List<ConfirmDevolutionRequest> request) {

        if (StringUtils.isEmpty(collaboratorUid)) {
            throw new ClientErrorException(ErrorType.VALIDATION, messageService.get(Message.COLLABORATOR_NOT_INFORMED));
        }

        if (StringUtils.isEmpty(company)) {
            throw new ClientErrorException(ErrorType.VALIDATION, messageService.get(Message.COMPANY_INVALID));
        }

        if (Objects.isNull(storeCode)) {
            throw new ClientErrorException(ErrorType.VALIDATION, messageService.get(Message.STORE_CODE_NOT_INFORMED));
        }

        if (StringUtils.isEmpty(locale)) {
            throw new ClientErrorException(ErrorType.VALIDATION, messageService.get(Message.LOCALE_NOT_INFORMED));
        }

        if (Objects.isNull(request)) {
            throw new ClientErrorException(ErrorType.VALIDATION, messageService.get(Message.REQUEST_INVALID));
        }
    }
}