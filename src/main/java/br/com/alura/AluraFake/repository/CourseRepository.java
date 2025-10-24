package br.com.alura.AluraFake.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.alura.AluraFake.model.Course;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long>{
    Optional<Course> findById(Long id);
}
