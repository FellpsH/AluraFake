package br.com.alura.AluraFake.exception;

public class InvalidTaskOrderException extends RuntimeException {
    public InvalidTaskOrderException(String message) {
        super(message);
    }
    
    public InvalidTaskOrderException(String message, Throwable cause) {
        super(message, cause);
    }
}
