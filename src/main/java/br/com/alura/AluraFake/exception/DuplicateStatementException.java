package br.com.alura.AluraFake.exception;

public class DuplicateStatementException extends RuntimeException {
    public DuplicateStatementException(String message) {
        super(message);
    }
    public DuplicateStatementException(String message, Throwable cause) {
        super(message, cause);
    }
    
}
