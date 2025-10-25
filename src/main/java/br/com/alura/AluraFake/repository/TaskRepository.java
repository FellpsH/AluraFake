package br.com.alura.AluraFake.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.alura.AluraFake.model.Task;
import br.com.alura.AluraFake.model.Course;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Long> {
   
    List<Task> findByCourse(Course course);

    List<Task> findByCourseOrderByOrderAsc(Course course);

    Optional<Task> findByCourseAndOrder(Course course, Integer order);

    boolean existsByCourseAndOrder(Course course, Integer order);

    boolean existsByCourseAndStatement(Course course, String statement);

    long countByCourse(Course course);

    @Query("SELECT MAX(t.order) FROM Task t WHERE t.course = :course")
    Optional<Integer> findMaxOrderByCourse(@Param("course") Course course);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.course = :course AND TYPE(t) = :type")
    long countByCourseAndType(@Param("course") Course course, @Param("type") Class<? extends Task> type);

    @Query("SELECT t FROM Task t WHERE t.course = :course AND t.order >= :order ORDER BY t.order ASC")
    List<Task> findByCourseAndOrderGreaterThanEqual(@Param("course") Course course, @Param("order") Integer order);
}