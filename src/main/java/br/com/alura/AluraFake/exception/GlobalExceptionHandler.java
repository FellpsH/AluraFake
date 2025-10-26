package br.com.alura.AluraFake.exception;

import br.com.alura.AluraFake.dto.ErrorItemDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

@ControllerAdvice
public class GlobalExceptionHandler {

    // Bean Validation (Validar se os dados da requisição são válidos)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<List<ErrorItemDTO>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        List<ErrorItemDTO> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(ErrorItemDTO::new)
                .toList();
        return ResponseEntity.badRequest().body(errors);
    }

    // Validações customizadas de regras de negócio
    
    @ExceptionHandler(InvalidTaskOrderException.class)
    public ResponseEntity<ErrorItemDTO> handleInvalidTaskOrder(InvalidTaskOrderException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorItemDTO("order", ex.getMessage()));
    }

    @ExceptionHandler(DuplicateStatementException.class)
    public ResponseEntity<ErrorItemDTO> handleDuplicateStatement(DuplicateStatementException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorItemDTO("statement", ex.getMessage()));
    }

    @ExceptionHandler(CourseNotBuildingException.class)
    public ResponseEntity<ErrorItemDTO> handleCourseNotBuilding(CourseNotBuildingException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorItemDTO("status", ex.getMessage()));
    }

    @ExceptionHandler(InvalidSequenceException.class)
    public ResponseEntity<ErrorItemDTO> handleInvalidSequence(InvalidSequenceException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorItemDTO("order", ex.getMessage()));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorItemDTO> handleGenericRuntimeException(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorItemDTO("error", "Erro interno no servidor: " + ex.getMessage()));
    }

    @ExceptionHandler(UserNotInstructorException.class)
    public ResponseEntity<ErrorItemDTO> handleUserNotInstructor(UserNotInstructorException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorItemDTO("role", ex.getMessage()));
    }
}