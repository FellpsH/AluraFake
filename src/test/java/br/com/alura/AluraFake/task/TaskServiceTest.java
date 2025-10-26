package br.com.alura.AluraFake.task;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.ActiveProfiles;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.alura.AluraFake.service.TaskService;
import br.com.alura.AluraFake.model.Course;
import br.com.alura.AluraFake.model.OpenTextTask;
import br.com.alura.AluraFake.model.User;
import br.com.alura.AluraFake.dto.NewOpenTextTaskDTO;
import br.com.alura.AluraFake.model.type.UserRole;
import br.com.alura.AluraFake.repository.CourseRepository;
import br.com.alura.AluraFake.repository.TaskRepository;
import br.com.alura.AluraFake.repository.UserRepository;
import br.com.alura.AluraFake.exception.DuplicateStatementException;
import br.com.alura.AluraFake.exception.InvalidSequenceException;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TaskServiceTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TaskRepository taskRepository;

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
    void shouldCreateOpenTextTask() {
        NewOpenTextTaskDTO dto = new NewOpenTextTaskDTO();
        dto.setCourseId(course.getId());
        dto.setStatement("What did you learn today?");
        dto.setOrder(1);

        OpenTextTask task = taskService.createOpenTextTask(dto);

        assertNotNull(task.getId());
        assertEquals("What did you learn today?", task.getStatement());
        assertEquals(1, task.getOrder());
    }

    @Test
    void shouldThrowExceptionWhenStatementIsDuplicated() {
        NewOpenTextTaskDTO dto1 = new NewOpenTextTaskDTO();
        dto1.setCourseId(course.getId());
        dto1.setStatement("What is Java?");
        dto1.setOrder(1);
        taskService.createOpenTextTask(dto1);

        NewOpenTextTaskDTO dto2 = new NewOpenTextTaskDTO();
        dto2.setCourseId(course.getId());
        dto2.setStatement("What is Java?");
        dto2.setOrder(2);

        assertThrows(DuplicateStatementException.class, () -> taskService.createOpenTextTask(dto2));
    }

    @Test
    void shouldThrowExceptionWhenSequenceIsNotContinuous() {
        NewOpenTextTaskDTO dto = new NewOpenTextTaskDTO();
        dto.setCourseId(course.getId());
        dto.setStatement("Question");
        dto.setOrder(5); // No tasks exist, max order is 0

        assertThrows(InvalidSequenceException.class, () -> taskService.createOpenTextTask(dto));
    }

    @Test
    void shouldReorderTasksWhenInsertingAtExistingOrder() {
        // Create tasks at order 1, 2, 3
        createOpenTextTask("Task 1", 1);
        createOpenTextTask("Task 2", 2);
        createOpenTextTask("Task 3", 3);

        // Insert new task at order 2
        NewOpenTextTaskDTO dto = new NewOpenTextTaskDTO();
        dto.setCourseId(course.getId());
        dto.setStatement("New Task at 2");
        dto.setOrder(2);
        taskService.createOpenTextTask(dto);

        // Verify reordering
        assertEquals(4, taskRepository.countByCourse(course));
        assertTrue(taskRepository.existsByCourseAndOrder(course, 1));
        assertTrue(taskRepository.existsByCourseAndOrder(course, 2));
        assertTrue(taskRepository.existsByCourseAndOrder(course, 3));
        assertTrue(taskRepository.existsByCourseAndOrder(course, 4));
    }

    private void createOpenTextTask(String statement, Integer order) {
        NewOpenTextTaskDTO dto = new NewOpenTextTaskDTO();
        dto.setCourseId(course.getId());
        dto.setStatement(statement);
        dto.setOrder(order);
        taskService.createOpenTextTask(dto);
    }
}