package br.com.alura.AluraFake.service;

import org.springframework.stereotype.Service;

import br.com.alura.AluraFake.dto.NewCourseDTO;
import br.com.alura.AluraFake.model.Course;
import br.com.alura.AluraFake.model.User;
import br.com.alura.AluraFake.model.type.CourseStatus;
import br.com.alura.AluraFake.dto.CourseListItemDTO;
import br.com.alura.AluraFake.dto.ErrorItemDTO;
import br.com.alura.AluraFake.repository.CourseRepository;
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
    public CourseService(CourseRepository courseRepository, UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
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
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Curso não encontrado"));
        if(course.getStatus() != CourseStatus.BUILDING) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorItemDTO("status", "Curso não pode ser publicado"));
        }
        courseRepository.save(course);
        return ResponseEntity.ok().build();
    }
}
