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
        InvalidTaskOrderException ex = new InvalidTaskOrderException("Invalid order");
        
        ResponseEntity<ErrorItemDTO> response = handler.handleInvalidTaskOrder(ex);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("order", response.getBody().getField());
        assertEquals("Invalid order", response.getBody().getMessage());
    }

    @Test
    void shouldHandleDuplicateStatementException() {
        DuplicateStatementException ex = new DuplicateStatementException("Duplicate statement");
        
        ResponseEntity<ErrorItemDTO> response = handler.handleDuplicateStatement(ex);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("statement", response.getBody().getField());
        assertEquals("Duplicate statement", response.getBody().getMessage());
    }

    @Test
    void shouldHandleCourseNotBuildingException() {
        CourseNotBuildingException ex = new CourseNotBuildingException("Course is not in BUILDING status");
        
        ResponseEntity<ErrorItemDTO> response = handler.handleCourseNotBuilding(ex);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("status", response.getBody().getField());
        assertEquals("Course is not in BUILDING status", response.getBody().getMessage());
    }

    @Test
    void shouldHandleInvalidSequenceException() {
        InvalidSequenceException ex = new InvalidSequenceException("Invalid sequence");
        
        ResponseEntity<ErrorItemDTO> response = handler.handleInvalidSequence(ex);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("order", response.getBody().getField());
        assertEquals("Invalid sequence", response.getBody().getMessage());
    }

    @Test
    void shouldHandleGenericRuntimeException() {
        RuntimeException ex = new RuntimeException("Generic error");
        
        ResponseEntity<ErrorItemDTO> response = handler.handleGenericRuntimeException(ex);
        
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("error", response.getBody().getField());
        assertTrue(response.getBody().getMessage().contains("Generic error"));
    }
}