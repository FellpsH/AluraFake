package br.com.alura.AluraFake.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.alura.AluraFake.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long>{

}
