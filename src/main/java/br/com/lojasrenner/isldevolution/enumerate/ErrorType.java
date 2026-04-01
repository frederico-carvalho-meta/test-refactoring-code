package br.com.lojasrenner.isldevolution.enumerate;

import org.springframework.http.HttpStatus;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum ErrorType {

    BUSINESS(HttpStatus.BAD_REQUEST),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR),
    NOT_AUTHORIZED(HttpStatus.UNAUTHORIZED),
    NOT_FOUND(HttpStatus.NOT_FOUND),
    VALIDATION(HttpStatus.BAD_REQUEST),
    //Is not a error, is here because we are still defining how to design the statuses.
    NO_CONTENT(HttpStatus.NO_CONTENT),
    PRECONDITION_FAILED(HttpStatus.PRECONDITION_FAILED),
    REQUEST_TIMEOUT(HttpStatus.REQUEST_TIMEOUT),
    INVALID_EMAIL(HttpStatus.BAD_REQUEST);

    private final HttpStatus httpStatus;
}