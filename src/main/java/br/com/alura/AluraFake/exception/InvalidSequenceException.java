package br.com.alura.AluraFake.exception;

public class InvalidSequenceException extends RuntimeException {
    public InvalidSequenceException(String message) {
        super(message);
    }
    public InvalidSequenceException(String message, Throwable cause) {
        super(message, cause);
    }
    
}
