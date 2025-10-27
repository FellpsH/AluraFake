package br.com.alura.AluraFake.service;

import org.springframework.stereotype.Service;

import br.com.alura.AluraFake.dto.NewCourseDTO;
import br.com.alura.AluraFake.model.Course;
import br.com.alura.AluraFake.model.Task;
import br.com.alura.AluraFake.model.OpenTextTask;
import br.com.alura.AluraFake.model.SingleChoiceTask;
import br.com.alura.AluraFake.model.MultipleChoiceTask;
import br.com.alura.AluraFake.model.User;
import br.com.alura.AluraFake.model.type.CourseStatus;
import br.com.alura.AluraFake.dto.CourseListItemDTO;
import br.com.alura.AluraFake.exception.CourseNotBuildingException;
import br.com.alura.AluraFake.exception.InvalidSequenceException;
import br.com.alura.AluraFake.repository.CourseRepository;
import br.com.alura.AluraFake.repository.TaskRepository;
import br.com.alura.AluraFake.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    
    public CourseService(CourseRepository courseRepository, UserRepository userRepository, TaskRepository taskRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    public ResponseEntity<CourseListItemDTO> createCourse(NewCourseDTO newCourse) {

        Course course = new Course(
            newCourse.getTitle(), 
            newCourse.getDescription(), 
            userRepository.findByEmail(newCourse.getEmailInstructor())
                .filter(User::isInstructor)
                .orElseThrow(() -> new RuntimeException("User is not an instructor")));

        courseRepository.save(course);
        return ResponseEntity.status(HttpStatus.CREATED).body(new CourseListItemDTO(course));
    }

    public ResponseEntity<List<CourseListItemDTO>> listAllCourses() {
        List<CourseListItemDTO> courses = courseRepository.findAll().stream()
                .map(CourseListItemDTO::new)
                .toList();
        return ResponseEntity.ok(courses);
    }

    public ResponseEntity<CourseListItemDTO> publishCourse(Long id) {
        // Validate that course exists
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        
        // Validate course is in BUILDING status
        if(course.getStatus() != CourseStatus.BUILDING) {
            throw new CourseNotBuildingException("Course is not in building mode");
        }
        
        // Validate that it has at least 1 task of each type
        long openTextCount = taskRepository.countByCourseAndType(course, OpenTextTask.class);
        long singleChoiceCount = taskRepository.countByCourseAndType(course, SingleChoiceTask.class);
        long multipleChoiceCount = taskRepository.countByCourseAndType(course, MultipleChoiceTask.class);
        
        if(openTextCount == 0) {
            throw new RuntimeException("Course must have at least one open text task");
        }
        
        if(singleChoiceCount == 0) {
            throw new RuntimeException("Course must have at least one single choice task");
        }
        
        if(multipleChoiceCount == 0) {
            throw new RuntimeException("Course must have at least one multiple choice task");
        }
        
        // Validate that tasks have continuous sequence order
        List<Task> tasks = taskRepository.findByCourseOrderByOrderAsc(course);
        validateTaskSequence(tasks);
        
        // Update status to PUBLISHED and set publishedAt
        course.publish();
        courseRepository.save(course);
        
        return ResponseEntity.ok(new CourseListItemDTO(course));
    }
    
    private void validateTaskSequence(List<Task> tasks) {
        if(tasks.isEmpty()) {
            return;
        }
        
        for(int i = 0; i < tasks.size(); i++) {
            int expectedOrder = i + 1;
            int actualOrder = tasks.get(i).getOrder();
            
            if(actualOrder != expectedOrder) {
                throw new InvalidSequenceException(
                    String.format("Invalid task sequence. Expected order %d but found %d", 
                        expectedOrder, actualOrder));
            }
        }
    }
}
