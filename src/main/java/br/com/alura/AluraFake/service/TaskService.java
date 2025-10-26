package br.com.alura.AluraFake.service;

import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.Collectors;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.alura.AluraFake.model.Course;
import br.com.alura.AluraFake.model.MultipleChoiceTask;
import br.com.alura.AluraFake.model.OpenTextTask;
import br.com.alura.AluraFake.model.SingleChoiceTask;
import br.com.alura.AluraFake.model.Task;
import br.com.alura.AluraFake.model.TaskOption;
import br.com.alura.AluraFake.dto.NewMultipleChoiceTaskDTO;
import br.com.alura.AluraFake.dto.NewOpenTextTaskDTO;
import br.com.alura.AluraFake.dto.NewSingleChoiceTaskDTO;
import br.com.alura.AluraFake.dto.TaskOptionDTO;
import br.com.alura.AluraFake.model.type.CourseStatus;
import br.com.alura.AluraFake.exception.CourseNotBuildingException;
import br.com.alura.AluraFake.exception.DuplicateStatementException;
import br.com.alura.AluraFake.exception.InvalidSequenceException;
import br.com.alura.AluraFake.exception.InvalidTaskOrderException;
import br.com.alura.AluraFake.repository.CourseRepository;
import br.com.alura.AluraFake.repository.TaskRepository;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final CourseRepository courseRepository;
    private final EntityManager em; 

    public TaskService(TaskRepository taskRepository, CourseRepository courseRepository, EntityManager entityManager) {
        this.taskRepository = taskRepository;
        this.courseRepository = courseRepository;
        this.em = entityManager;
    }

    // ========== CREATE OPEN TEXT TASK ==========

    public OpenTextTask createOpenTextTask(NewOpenTextTaskDTO dto) {
        Course course = findCourse(dto.getCourseId());
        
        validateCourseIsBuilding(course);
        validateStatementNotDuplicated(course, dto.getStatement());
        validateSequenceContinuity(course, dto.getOrder());
        
        reorderTasksIfNecessary(course, dto.getOrder());
        
        OpenTextTask task = new OpenTextTask(dto.getStatement(), dto.getOrder(), course);
        return taskRepository.save(task);
    }

    // ========== VALIDATIONS ==========

    private Course findCourse(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));
    }

    private void validateCourseIsBuilding(Course course) {
        if (course.getStatus() != CourseStatus.BUILDING) {
            throw new CourseNotBuildingException("Cannot add tasks to a course that is not in BUILDING status");
        }
    }

    private void validateStatementNotDuplicated(Course course, String statement) {
        if (taskRepository.existsByCourseAndStatement(course, statement)) {
            throw new DuplicateStatementException("A task with this statement already exists in this course");
        }
    }

    private void validateSequenceContinuity(Course course, Integer order) {
        if (order <= 0) {
            throw new InvalidTaskOrderException("Order must be a positive integer");
        }

        Integer maxOrder = taskRepository.findMaxOrderByCourse(course).orElse(0);
        
        if (order > maxOrder + 1) {
            throw new InvalidSequenceException(
                String.format("Order must be at most %d to maintain continuous sequence. Current max order is %d", 
                    maxOrder + 1, maxOrder)
            );
        }
    }

    private void reorderTasksIfNecessary(Course course, Integer order) {
        if (taskRepository.existsByCourseAndOrder(course, order)) {
            List<Task> tasksToReorder = taskRepository.findByCourseAndOrderGreaterThanEqual(course, order);
            
            // Step 1: Move to temporary high values to avoid conflicts
            int tempBase = 10000;
            for (int i = 0; i < tasksToReorder.size(); i++) {
                tasksToReorder.get(i).setOrder(tempBase + i);
            }
            taskRepository.saveAll(tasksToReorder);
            em.flush();
            
            // Step 2: Move to final correct values
            for (int i = 0; i < tasksToReorder.size(); i++) {
                tasksToReorder.get(i).setOrder(order + i + 1);
            }
            taskRepository.saveAll(tasksToReorder);
            em.flush();
        }
    }

    // ========== CREATE SINGLE CHOICE TASK ==========

    public SingleChoiceTask createSingleChoiceTask(NewSingleChoiceTaskDTO dto) {
        Course course = findCourse(dto.getCourseId());
        
        validateCourseIsBuilding(course);
        validateStatementNotDuplicated(course, dto.getStatement());
        validateSequenceContinuity(course, dto.getOrder());
        validateSingleChoiceOptions(dto.getOptions(), dto.getStatement());
        
        reorderTasksIfNecessary(course, dto.getOrder());
        
        List<TaskOption> options = dto.getOptions().stream()
                .map(opt -> new TaskOption(opt.getOption(), opt.getIsCorrect()))
                .collect(Collectors.toList());
        
        SingleChoiceTask task = new SingleChoiceTask(dto.getStatement(), dto.getOrder(), course, options);
        return taskRepository.save(task);
    }
    
    // ========== SINGLE CHOICE VALIDATIONS ==========

    private void validateSingleChoiceOptions(List<TaskOptionDTO> options, String statement) {
        // Validate exactly one correct option
        long correctCount = options.stream().filter(TaskOptionDTO::getIsCorrect).count();
        if (correctCount != 1) {
            throw new InvalidTaskOrderException(
                String.format("Single choice task must have exactly one correct option, but found %d", correctCount)
            );
        }

        // Validate no duplicate options
        validateNoDuplicateOptions(options);
        
        // Validate options are not equal to statement
        validateOptionsNotEqualToStatement(options, statement);
    }

    // ========== HELPER VALIDATIONS ==========

    private void validateNoDuplicateOptions(List<TaskOptionDTO> options) {
        Set<String> uniqueOptions = new HashSet<>();
        for (TaskOptionDTO option : options) {
            String normalized = option.getOption().trim().toLowerCase();
            if (!uniqueOptions.add(normalized)) {
                throw new InvalidTaskOrderException(
                    String.format("Duplicate option found: '%s'", option.getOption())
                );
            }
        }
    }

    private void validateOptionsNotEqualToStatement(List<TaskOptionDTO> options, String statement) {
        String normalizedStatement = statement.trim().toLowerCase();
        for (TaskOptionDTO option : options) {
            if (option.getOption().trim().toLowerCase().equals(normalizedStatement)) {
                throw new InvalidTaskOrderException(
                    "Options cannot be equal to the statement"
                );
            }
        }
    }

    // ========== CREATE MULTIPLE CHOICE TASK ==========

    public MultipleChoiceTask createMultipleChoiceTask(NewMultipleChoiceTaskDTO dto) {
        Course course = findCourse(dto.getCourseId());
        
        validateCourseIsBuilding(course);
        validateStatementNotDuplicated(course, dto.getStatement());
        validateSequenceContinuity(course, dto.getOrder());
        validateMultipleChoiceOptions(dto.getOptions(), dto.getStatement());
        
        reorderTasksIfNecessary(course, dto.getOrder());
        
        List<TaskOption> options = dto.getOptions().stream()
                .map(opt -> new TaskOption(opt.getOption(), opt.getIsCorrect()))
                .collect(Collectors.toList());
        
        MultipleChoiceTask task = new MultipleChoiceTask(dto.getStatement(), dto.getOrder(), course, options);
        return taskRepository.save(task);
    }

    // ========== MULTIPLE CHOICE VALIDATIONS ==========

    private void validateMultipleChoiceOptions(List<TaskOptionDTO> options, String statement) {
        long correctCount = options.stream().filter(TaskOptionDTO::getIsCorrect).count();
        long incorrectCount = options.size() - correctCount;

        // Validate at least 2 correct options
        if (correctCount < 2) {
            throw new InvalidTaskOrderException(
                String.format("Multiple choice task must have at least 2 correct options, but found %d", correctCount)
            );
        }

        // Validate at least 1 incorrect option
        if (incorrectCount < 1) {
            throw new InvalidTaskOrderException(
                "Multiple choice task must have at least 1 incorrect option"
            );
        }

        // Validate no duplicate options
        validateNoDuplicateOptions(options);
        
        // Validate options are not equal to statement
        validateOptionsNotEqualToStatement(options, statement);
    }
}