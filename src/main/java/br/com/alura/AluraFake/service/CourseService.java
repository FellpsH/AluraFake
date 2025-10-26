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
import br.com.alura.AluraFake.dto.ErrorItemDTO;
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

    public ResponseEntity<?> createCourse(NewCourseDTO newCourse) {
        //TODO: Implementar o bonus no futuro
        //Caso implemente o bonus, pegue o instrutor logado
        // Optional<User> possibleAuthor = userRepository
        //         .findByEmail(newCourse.getEmailInstructor())
        //         .filter(User::isInstructor);

        // if(possibleAuthor.isEmpty()) {
        //     return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        //             .body(new ErrorItemDTO("emailInstructor", "Usuário não é um instrutor"));
        // }

        Course course = new Course(
            newCourse.getTitle(), 
            newCourse.getDescription(), 
            userRepository.findByEmail(newCourse.getEmailInstructor())
                .filter(User::isInstructor)
                .orElseThrow(() -> new RuntimeException("Usuário não é um instrutor")));

        courseRepository.save(course);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    public ResponseEntity<List<CourseListItemDTO>> listAllCourses() {
        List<CourseListItemDTO> courses = courseRepository.findAll().stream()
                .map(CourseListItemDTO::new)
                .toList();
        return ResponseEntity.ok(courses);
    }

    public ResponseEntity<?> publishCourse(Long id) {
        // Validar que curso existe
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Curso não encontrado"));
        
        // Validar curso está em status BUILDING
        if(course.getStatus() != CourseStatus.BUILDING) {
            throw new CourseNotBuildingException("Curso não está em modo de construção");
        }
        
        // Validar que tem pelo menos 1 atividade de cada tipo
        long openTextCount = taskRepository.countByCourseAndType(course, OpenTextTask.class);
        long singleChoiceCount = taskRepository.countByCourseAndType(course, SingleChoiceTask.class);
        long multipleChoiceCount = taskRepository.countByCourseAndType(course, MultipleChoiceTask.class);
        
        if(openTextCount == 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorItemDTO("tasks", "Curso deve ter pelo menos uma atividade de texto aberto"));
        }
        
        if(singleChoiceCount == 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorItemDTO("tasks", "Curso deve ter pelo menos uma atividade de escolha única"));
        }
        
        if(multipleChoiceCount == 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorItemDTO("tasks", "Curso deve ter pelo menos uma atividade de múltipla escolha"));
        }
        
        // Validar que as atividades têm ordem em sequência contínua
        List<Task> tasks = taskRepository.findByCourseOrderByOrderAsc(course);
        validateTaskSequence(tasks);
        
        // Atualizar status para PUBLISHED e setar publishedAt
        course.publish();
        courseRepository.save(course);
        
        return ResponseEntity.ok().build();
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
                    String.format("Sequência de atividades inválida. Esperado ordem %d mas encontrado %d", 
                        expectedOrder, actualOrder));
            }
        }
    }
}
