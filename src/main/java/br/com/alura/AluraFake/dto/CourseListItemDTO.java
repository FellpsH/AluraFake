package br.com.alura.AluraFake.dto;

import java.io.Serializable;

import br.com.alura.AluraFake.model.Course;
import br.com.alura.AluraFake.model.type.CourseStatus;

public class CourseListItemDTO implements Serializable {

    private Long id;
    private String title;
    private String description;
    private CourseStatus status;

    public CourseListItemDTO(Course course) {
        this.id = course.getId();
        this.title = course.getTitle();
        this.description = course.getDescription();
        this.status = course.getStatus();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public CourseStatus getStatus() {
        return status;
    }
}
