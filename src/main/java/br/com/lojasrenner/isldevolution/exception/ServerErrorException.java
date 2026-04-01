package br.com.lojasrenner.isldevolution.exception;

import java.util.Map;

import br.com.lojasrenner.isldevolution.enumerate.ErrorType;

public class ServerErrorException extends AbstractErrorException {

    private static final long serialVersionUID = -5809529426540256544L;
    private ErrorType errorType = ErrorType.INTERNAL_ERROR;

    public ServerErrorException(String msg) {
        super(msg);
    }

    public ServerErrorException(String msg, String title) {
        super(msg);
    }

    public ServerErrorException(String msg, Throwable th) {
        super(msg, th);
    }

    public ServerErrorException(String msg, ErrorType errorType, Throwable th) {
        super(msg, th);
        this.errorType = errorType;
    }

    public ServerErrorException(String msg, Map<String, String> details) {
        super(msg, details);
    }

    @Override
    public ErrorType getErrorType() {
        return errorType;
    }
}