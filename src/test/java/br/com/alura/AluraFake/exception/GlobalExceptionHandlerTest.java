package br.com.alura.AluraFake.exception;

import br.com.alura.AluraFake.dto.ErrorItemDTO;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldHandleInvalidTaskOrderException() {
        InvalidTaskOrderException ex = new InvalidTaskOrderException("Ordem inválida");
        
        ResponseEntity<ErrorItemDTO> response = handler.handleInvalidTaskOrder(ex);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("order", response.getBody().getField());
        assertEquals("Ordem inválida", response.getBody().getMessage());
    }

    @Test
    void shouldHandleDuplicateStatementException() {
        DuplicateStatementException ex = new DuplicateStatementException("Enunciado duplicado");
        
        ResponseEntity<ErrorItemDTO> response = handler.handleDuplicateStatement(ex);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("statement", response.getBody().getField());
        assertEquals("Enunciado duplicado", response.getBody().getMessage());
    }

    @Test
    void shouldHandleCourseNotBuildingException() {
        CourseNotBuildingException ex = new CourseNotBuildingException("Curso não está em BUILDING");
        
        ResponseEntity<ErrorItemDTO> response = handler.handleCourseNotBuilding(ex);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("status", response.getBody().getField());
        assertEquals("Curso não está em BUILDING", response.getBody().getMessage());
    }

    @Test
    void shouldHandleInvalidSequenceException() {
        InvalidSequenceException ex = new InvalidSequenceException("Sequência inválida");
        
        ResponseEntity<ErrorItemDTO> response = handler.handleInvalidSequence(ex);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("order", response.getBody().getField());
        assertEquals("Sequência inválida", response.getBody().getMessage());
    }

    @Test
    void shouldHandleGenericRuntimeException() {
        RuntimeException ex = new RuntimeException("Erro genérico");
        
        ResponseEntity<ErrorItemDTO> response = handler.handleGenericRuntimeException(ex);
        
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("error", response.getBody().getField());
        assertTrue(response.getBody().getMessage().contains("Erro genérico"));
    }
}