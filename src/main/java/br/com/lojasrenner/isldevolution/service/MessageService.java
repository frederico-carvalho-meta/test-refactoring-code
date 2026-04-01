package br.com.lojasrenner.isldevolution.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import br.com.lojasrenner.isldevolution.enumerate.Message;

@Service
public class MessageService {

    @Autowired
    private MessageSource messageSource;

    public String get(final Message mensagem, final Object... args) {
        if (mensagem == null) {
            return "";
        }

        return messageSource.getMessage(mensagem.getMessage(), args, LocaleContextHolder.getLocale());
    }
}