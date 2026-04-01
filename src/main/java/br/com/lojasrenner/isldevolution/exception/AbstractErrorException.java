package br.com.lojasrenner.isldevolution.exception;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.google.common.collect.ImmutableMap;

import br.com.lojasrenner.isldevolution.enumerate.ErrorType;
import lombok.Getter;

@Getter
public abstract class AbstractErrorException extends RuntimeException {

	private static final long serialVersionUID = -8004100005407012963L;

	private final Map<String, String> details;

	public AbstractErrorException(String msg) {
		super(msg);
		details = new ConcurrentHashMap<>();
	}

	public AbstractErrorException(String msg, Throwable th) {
		super(msg, th);
		details = new ConcurrentHashMap<>();
	}

	public AbstractErrorException(String msg, Map<String, String> details) {
		super(msg);
		this.details = ImmutableMap.copyOf(details);
	}

	public abstract ErrorType getErrorType();
}