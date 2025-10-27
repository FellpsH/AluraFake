package br.com.alura.AluraFake.course;

import br.com.alura.AluraFake.controller.CourseController;
import br.com.alura.AluraFake.dto.CourseListItemDTO;
import br.com.alura.AluraFake.dto.NewCourseDTO;
import br.com.alura.AluraFake.exception.CourseNotBuildingException;
import br.com.alura.AluraFake.exception.InvalidSequenceException;
import br.com.alura.AluraFake.model.Course;
import br.com.alura.AluraFake.model.User;
import br.com.alura.AluraFake.model.type.UserRole;
import br.com.alura.AluraFake.service.CourseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourseController.class)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CourseService courseService;  

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void newCourseDTO__should_return_bad_request_when_email_is_invalid() throws Exception {

        NewCourseDTO newCourseDTO = new NewCourseDTO();
        newCourseDTO.setTitle("Java");
        newCourseDTO.setDescription("Curso de Java");
        newCourseDTO.setEmailInstructor("paulo@alura.com.br");

        doThrow(new RuntimeException("User is not an instructor"))
                .when(courseService).createCourse(any(NewCourseDTO.class));

        mockMvc.perform(post("/course/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newCourseDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("User is not an instructor"));
    }


    @Test
    void newCourseDTO__should_return_bad_request_when_email_is_no_instructor() throws Exception {

        NewCourseDTO newCourseDTO = new NewCourseDTO();
        newCourseDTO.setTitle("Java");
        newCourseDTO.setDescription("Curso de Java");
        newCourseDTO.setEmailInstructor("paulo@alura.com.br");

        doThrow(new RuntimeException("User is not an instructor"))
                .when(courseService).createCourse(any(NewCourseDTO.class));

        mockMvc.perform(post("/course/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newCourseDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("User is not an instructor"));
    }

    @Test
    void newCourseDTO__should_return_created_when_new_course_request_is_valid() throws Exception {

        NewCourseDTO newCourseDTO = new NewCourseDTO();
        newCourseDTO.setTitle("Java");
        newCourseDTO.setDescription("Curso de Java");
        newCourseDTO.setEmailInstructor("paulo@alura.com.br");

        User instructor = new User("Paulo", "paulo@alura.com.br", UserRole.INSTRUCTOR, "123456");
        Course course = new Course("Java", "Curso de Java", instructor);
        CourseListItemDTO courseDTO = new CourseListItemDTO(course);

        doReturn(ResponseEntity.status(HttpStatus.CREATED).body(courseDTO))
                .when(courseService).createCourse(any(NewCourseDTO.class));

        mockMvc.perform(post("/course/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newCourseDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Java"));

        verify(courseService, times(1)).createCourse(any(NewCourseDTO.class));
    }

    @Test
    void listAllCourses__should_list_all_courses() throws Exception {
        User paulo = new User("Paulo", "paulo@alua.com.br", UserRole.INSTRUCTOR);

        Course java = new Course("Java", "Curso de java", paulo);
        Course hibernate = new Course("Hibernate", "Curso de hibernate", paulo);
        Course spring = new Course("Spring", "Curso de spring", paulo);

        List<CourseListItemDTO> courses = Arrays.asList(
                new CourseListItemDTO(java),
                new CourseListItemDTO(hibernate),
                new CourseListItemDTO(spring)
        );

        doReturn(ResponseEntity.ok(courses)).when(courseService).listAllCourses();
        
        mockMvc.perform(get("/course/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Java"))
                .andExpect(jsonPath("$[0].description").value("Curso de java"))
                .andExpect(jsonPath("$[1].title").value("Hibernate"))
                .andExpect(jsonPath("$[1].description").value("Curso de hibernate"))
                .andExpect(jsonPath("$[2].title").value("Spring"))
                .andExpect(jsonPath("$[2].description").value("Curso de spring"));
    }

    @Test
    void publishCourse__should_return_ok_when_course_is_published_successfully() throws Exception {
        User instructor = new User("Paulo", "paulo@alura.com.br", UserRole.INSTRUCTOR, "123456");
        Course course = new Course("Java", "Curso de Java", instructor);
        course.publish();
        CourseListItemDTO courseDTO = new CourseListItemDTO(course);

        doReturn(ResponseEntity.ok(courseDTO))
                .when(courseService).publishCourse(anyLong());

        mockMvc.perform(post("/course/1/publish")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java"))
                .andExpect(jsonPath("$.status").value("PUBLISHED"));

        verify(courseService, times(1)).publishCourse(1L);
    }

    @Test
    void publishCourse__should_return_not_found_when_course_does_not_exist() throws Exception {
        doThrow(new RuntimeException("Course not found"))
                .when(courseService).publishCourse(anyLong());

        mockMvc.perform(post("/course/999/publish")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void publishCourse__should_return_bad_request_when_course_is_not_building() throws Exception {
        doThrow(new CourseNotBuildingException("Course is not in building mode"))
                .when(courseService).publishCourse(anyLong());

        mockMvc.perform(post("/course/1/publish")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.field").value("status"))
                .andExpect(jsonPath("$.message").value("Course is not in building mode"));
    }

    @Test
    void publishCourse__should_return_bad_request_when_missing_open_text_task() throws Exception {
        doThrow(new RuntimeException("Course must have at least one open text task"))
                .when(courseService).publishCourse(anyLong());

        mockMvc.perform(post("/course/1/publish")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Course must have at least one open text task"));
    }

    @Test
    void publishCourse__should_return_bad_request_when_missing_single_choice_task() throws Exception {
        doThrow(new RuntimeException("Course must have at least one single choice task"))
                .when(courseService).publishCourse(anyLong());

        mockMvc.perform(post("/course/1/publish")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Course must have at least one single choice task"));
    }

    @Test
    void publishCourse__should_return_bad_request_when_missing_multiple_choice_task() throws Exception {
        doThrow(new RuntimeException("Course must have at least one multiple choice task"))
                .when(courseService).publishCourse(anyLong());

        mockMvc.perform(post("/course/1/publish")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Course must have at least one multiple choice task"));
    }

    @Test
    void publishCourse__should_return_bad_request_when_task_sequence_is_invalid() throws Exception {
        doThrow(new InvalidSequenceException("Invalid task sequence. Expected order 2 but found 3"))
                .when(courseService).publishCourse(anyLong());

        mockMvc.perform(post("/course/1/publish")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.field").value("order"))
                .andExpect(jsonPath("$.message").value("Invalid task sequence. Expected order 2 but found 3"));
    }

}