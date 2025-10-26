package br.com.alura.AluraFake.task;

import java.util.Arrays;
import java.util.List;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.ActiveProfiles;

import br.com.alura.AluraFake.dto.TaskOptionDTO;
import br.com.alura.AluraFake.model.Course;
import br.com.alura.AluraFake.model.SingleChoiceTask;
import br.com.alura.AluraFake.repository.CourseRepository;
import br.com.alura.AluraFake.repository.UserRepository;
import br.com.alura.AluraFake.service.TaskService;
import br.com.alura.AluraFake.model.User;
import br.com.alura.AluraFake.model.type.UserRole;
import br.com.alura.AluraFake.dto.NewSingleChoiceTaskDTO;
import br.com.alura.AluraFake.exception.InvalidTaskOrderException;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;


@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SingleChoiceTaskServiceTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private CourseRepository courseRepository;


    @Autowired
    private UserRepository userRepository;

    private Course course;

    @BeforeEach
    void setUp() {
        User instructor = new User("Instructor", "instructor@test.com", UserRole.INSTRUCTOR, "123456");
        userRepository.save(instructor);
        
        course = new Course("Java Basics", "Learn Java", instructor);
        courseRepository.save(course);
    }

    @Test
    void shouldCreateSingleChoiceTask() {
        NewSingleChoiceTaskDTO dto = createValidDTO();

        SingleChoiceTask task = taskService.createSingleChoiceTask(dto);

        assertNotNull(task.getId());
        assertEquals("What is Java?", task.getStatement());
        assertEquals(1, task.getOrder());
        assertEquals(3, task.getOptions().size());
    }

    @Test
    void shouldThrowExceptionWhenNoCorrectOption() {
        NewSingleChoiceTaskDTO dto = createValidDTO();
        dto.getOptions().forEach(opt -> opt.setIsCorrect(false));

        assertThrows(InvalidTaskOrderException.class, () -> taskService.createSingleChoiceTask(dto));
    }

    @Test
    void shouldThrowExceptionWhenMultipleCorrectOptions() {
        NewSingleChoiceTaskDTO dto = createValidDTO();
        dto.getOptions().get(0).setIsCorrect(true);
        dto.getOptions().get(1).setIsCorrect(true);

        assertThrows(InvalidTaskOrderException.class, () -> taskService.createSingleChoiceTask(dto));
    }

    @Test
    void shouldThrowExceptionWhenDuplicateOptions() {
        NewSingleChoiceTaskDTO dto = createValidDTO();
        dto.getOptions().get(1).setOption("Java"); // Duplicate

        assertThrows(InvalidTaskOrderException.class, () -> taskService.createSingleChoiceTask(dto));
    }

    @Test
    void shouldThrowExceptionWhenOptionEqualsStatement() {
        NewSingleChoiceTaskDTO dto = createValidDTO();
        dto.getOptions().get(0).setOption("What is Java?"); // Same as statement

        assertThrows(InvalidTaskOrderException.class, () -> taskService.createSingleChoiceTask(dto));
    }

    private NewSingleChoiceTaskDTO createValidDTO() {
        NewSingleChoiceTaskDTO dto = new NewSingleChoiceTaskDTO();
        dto.setCourseId(course.getId());
        dto.setStatement("What is Java?");
        dto.setOrder(1);
        
        List<TaskOptionDTO> options = Arrays.asList(
            new TaskOptionDTO("Java", true),
            new TaskOptionDTO("Python", false),
            new TaskOptionDTO("C++", false)
        );
        dto.setOptions(options);
        
        return dto;
    }
}