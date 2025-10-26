package br.com.alura.AluraFake.task;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import br.com.alura.AluraFake.controller.InstructorController;
import br.com.alura.AluraFake.dto.CourseReportItemDTO;
import br.com.alura.AluraFake.dto.InstructorReportDTO;
import br.com.alura.AluraFake.exception.UserNotInstructorException;
import br.com.alura.AluraFake.model.Course;
import br.com.alura.AluraFake.model.User;
import br.com.alura.AluraFake.model.type.UserRole;
import br.com.alura.AluraFake.service.InstructorService;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InstructorController.class)
public class InstructorControllerTest {
    
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InstructorService instructorService;

    @Test
    void getInstructorCourses__should_return_report_with_courses() throws Exception {
        
        Course mockCourse = new Course("Java", "Curso de Java", 
                                       new User("Paulo", "paulo@alura.com.br", UserRole.INSTRUCTOR, "123456"));
        
        CourseReportItemDTO course1 = new CourseReportItemDTO(mockCourse, 10L);
    
        InstructorReportDTO report = new InstructorReportDTO(
                1L,
                "Paulo",
                Arrays.asList(course1),
                1L
        );
    
        doReturn(report).when(instructorService).getInstructorReport(1L);
    
        mockMvc.perform(get("/instructor/1/courses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.instructorId").value(1))
                .andExpect(jsonPath("$.instructorName").value("Paulo"))
                .andExpect(jsonPath("$.courses[0].title").value("Java"))
                .andExpect(jsonPath("$.totalPublishedCourses").value(1));
    }

    @Test
    void getInstructorCourses__should_return_empty_list_when_no_courses() throws Exception {
        InstructorReportDTO report = new InstructorReportDTO(
                1L,
                "Paulo",
                Collections.emptyList(),
                0L
        );

        doReturn(report).when(instructorService).getInstructorReport(1L);

        mockMvc.perform(get("/instructor/1/courses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courses").isEmpty())
                .andExpect(jsonPath("$.totalPublishedCourses").value(0));
    }

    @Test
    void getInstructorCourses__should_return_404_when_instructor_not_found() throws Exception {
        doThrow(new RuntimeException("Instrutor não encontrado"))
                .when(instructorService).getInstructorReport(999L);

        mockMvc.perform(get("/instructor/999/courses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void getInstructorCourses__should_return_400_when_user_is_not_instructor() throws Exception {
        doThrow(new UserNotInstructorException("Usuário não é um instrutor"))
                .when(instructorService).getInstructorReport(1L);

        mockMvc.perform(get("/instructor/1/courses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.field").value("role"))
                .andExpect(jsonPath("$.message").value("Usuário não é um instrutor"));
    }
}
