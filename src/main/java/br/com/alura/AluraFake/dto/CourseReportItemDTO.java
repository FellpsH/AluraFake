package br.com.alura.AluraFake.dto;

import java.time.LocalDateTime;

import br.com.alura.AluraFake.model.Course;
import br.com.alura.AluraFake.model.type.CourseStatus;

public class CourseReportItemDTO {
    
    private Long id;
    private String title;
    private CourseStatus status;
    private LocalDateTime publishedAt;
    private Long taskCount;

    public CourseReportItemDTO(Course course, Long taskCount) {
        this.id = course.getId();
        this.title = course.getTitle();
        this.status = course.getStatus();
        this.publishedAt = course.getPublishedAt();
        this.taskCount = taskCount;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public CourseStatus getStatus() {
        return status;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public Long getTaskCount() {
        return taskCount;
    }
}
