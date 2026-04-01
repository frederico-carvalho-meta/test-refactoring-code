package br.com.lojasrenner.isldevolution.exception;

import java.util.Map;

import br.com.lojasrenner.isldevolution.enumerate.ErrorType;

public class ClientErrorException extends AbstractErrorException {

    private static final long serialVersionUID = 1486297407038116871L;

    private final ErrorType errorType;

    public ClientErrorException(ErrorType errorType, String msg) {
        super(msg);
        this.errorType = errorType;
    }

    public ClientErrorException(ErrorType errorType, String msg, Map<String, String> details) {
        super(msg, details);
        this.errorType = errorType;
    }

    @Override
    public ErrorType getErrorType() {
        return errorType;
    }
}