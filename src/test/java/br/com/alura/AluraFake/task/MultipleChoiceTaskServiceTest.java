package br.com.alura.AluraFake.task;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.ActiveProfiles;

import br.com.alura.AluraFake.model.Course;
import br.com.alura.AluraFake.model.User;
import br.com.alura.AluraFake.model.type.UserRole;
import br.com.alura.AluraFake.repository.CourseRepository;
import br.com.alura.AluraFake.repository.UserRepository;

import br.com.alura.AluraFake.service.TaskService;
import br.com.alura.AluraFake.dto.NewMultipleChoiceTaskDTO;
import br.com.alura.AluraFake.exception.InvalidTaskOrderException;
import br.com.alura.AluraFake.dto.TaskOptionDTO;
import br.com.alura.AluraFake.model.MultipleChoiceTask;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.List;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MultipleChoiceTaskServiceTest {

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
    void shouldCreateMultipleChoiceTask() {
        NewMultipleChoiceTaskDTO dto = createValidDTO();

        MultipleChoiceTask task = taskService.createMultipleChoiceTask(dto);

        assertNotNull(task.getId());
        assertEquals("Select all databases", task.getStatement());
        assertEquals(1, task.getOrder());
        assertEquals(4, task.getOptions().size());
    }

    @Test
    void shouldThrowExceptionWhenLessThanTwoCorrectOptions() {
        NewMultipleChoiceTaskDTO dto = createValidDTO();
        // Only 1 correct
        dto.getOptions().get(0).setIsCorrect(true);
        dto.getOptions().get(1).setIsCorrect(false);
        dto.getOptions().get(2).setIsCorrect(false);
        dto.getOptions().get(3).setIsCorrect(false);

        assertThrows(InvalidTaskOrderException.class, () -> taskService.createMultipleChoiceTask(dto));
    }

    @Test
    void shouldThrowExceptionWhenNoIncorrectOption() {
        NewMultipleChoiceTaskDTO dto = createValidDTO();
        // All correct
        dto.getOptions().forEach(opt -> opt.setIsCorrect(true));

        assertThrows(InvalidTaskOrderException.class, () -> taskService.createMultipleChoiceTask(dto));
    }

    @Test
    void shouldThrowExceptionWhenDuplicateOptions() {
        NewMultipleChoiceTaskDTO dto = createValidDTO();
        dto.getOptions().get(1).setOption("MySQL"); // Duplicate

        assertThrows(InvalidTaskOrderException.class, () -> taskService.createMultipleChoiceTask(dto));
    }

    @Test
    void shouldThrowExceptionWhenOptionEqualsStatement() {
        NewMultipleChoiceTaskDTO dto = createValidDTO();
        dto.getOptions().get(0).setOption("Select all databases"); // Same as statement

        assertThrows(InvalidTaskOrderException.class, () -> taskService.createMultipleChoiceTask(dto));
    }

    private NewMultipleChoiceTaskDTO createValidDTO() {
        NewMultipleChoiceTaskDTO dto = new NewMultipleChoiceTaskDTO();
        dto.setCourseId(course.getId());
        dto.setStatement("Select all databases");
        dto.setOrder(1);
        
        List<TaskOptionDTO> options = Arrays.asList(
            new TaskOptionDTO("MySQL", true),
            new TaskOptionDTO("PostgreSQL", true),
            new TaskOptionDTO("Redis", true),
            new TaskOptionDTO("Java", false)
        );
        dto.setOptions(options);
        
        return dto;
    }
}