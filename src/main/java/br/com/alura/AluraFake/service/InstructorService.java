package br.com.alura.AluraFake.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.alura.AluraFake.dto.CourseReportItemDTO;
import br.com.alura.AluraFake.dto.InstructorReportDTO;
import br.com.alura.AluraFake.exception.UserNotInstructorException;
import br.com.alura.AluraFake.model.Course;
import br.com.alura.AluraFake.model.User;
import br.com.alura.AluraFake.repository.CourseRepository;
import br.com.alura.AluraFake.repository.TaskRepository;
import br.com.alura.AluraFake.repository.UserRepository;
import br.com.alura.AluraFake.model.type.CourseStatus;

@Service
@Transactional
public class InstructorService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final TaskRepository taskRepository;

    public InstructorService(UserRepository userRepository, 
                            CourseRepository courseRepository, 
                            TaskRepository taskRepository) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.taskRepository = taskRepository;
    }

    public InstructorReportDTO getInstructorReport(Long instructorId) {
        
        User instructor = userRepository.findById(instructorId)
                .orElseThrow(() -> new RuntimeException("Instrutor não encontrado"));

 
        if (!instructor.isInstructor()) {
            throw new UserNotInstructorException("Usuário não é um instrutor");
        }

        List<Course> courses = courseRepository.findByInstructor(instructor);

        List<CourseReportItemDTO> courseDTOs = courses.stream()
                .map(course -> new CourseReportItemDTO(
                        course,
                        taskRepository.countByCourse(course)
                ))
                .collect(Collectors.toList());

        long totalPublished = courseRepository.countByInstructorAndStatus(
                instructor, 
                CourseStatus.PUBLISHED
        );

        return new InstructorReportDTO(
                instructor.getId(),
                instructor.getName(),
                courseDTOs,
                totalPublished
        );
    }
}
