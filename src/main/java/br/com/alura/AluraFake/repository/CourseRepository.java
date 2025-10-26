package br.com.alura.AluraFake.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.alura.AluraFake.model.Course;
import br.com.alura.AluraFake.model.User;
import br.com.alura.AluraFake.model.type.CourseStatus;

public interface CourseRepository extends JpaRepository<Course, Long>{

    List<Course> findByInstructor(User instructor);
    
    long countByInstructorAndStatus(User instructor, CourseStatus status);
}
