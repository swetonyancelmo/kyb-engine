package br.com.kyb.kyb_engine.domain.exception;

public class CnpjNotFoundException extends RuntimeException {
    public CnpjNotFoundException(String message) {
        super(message);
    }
}
