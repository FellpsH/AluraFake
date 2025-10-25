package br.com.alura.AluraFake.exception;

public class CourseNotBuildingException extends RuntimeException {
    public CourseNotBuildingException(String message) {
        super(message);
    }
    public CourseNotBuildingException(String message, Throwable cause) {
        super(message, cause);
    }
    
}
