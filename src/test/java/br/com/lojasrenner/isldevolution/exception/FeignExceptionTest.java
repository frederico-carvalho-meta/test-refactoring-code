package br.com.lojasrenner.isldevolution.exception;

import feign.FeignException;

public class FeignExceptionTest extends FeignException {

	private static final long serialVersionUID = 1L;

	public FeignExceptionTest(final String message) {
		super(0, message);
	}
}