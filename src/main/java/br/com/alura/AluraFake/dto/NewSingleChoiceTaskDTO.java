package br.com.alura.AluraFake.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.Length;

import java.util.List;

public class NewSingleChoiceTaskDTO {

    @NotNull(message = "Course ID is required")
    private Long courseId;

    @NotBlank(message = "Statement is required")
    @Length(min = 4, max = 255, message = "Statement must be between 4 and 255 characters")
    private String statement;

    @NotNull(message = "Order is required")
    @Positive(message = "Order must be a positive integer")
    private Integer order;

    @NotNull(message = "Options are required")
    @Size(min = 2, max = 5, message = "Single choice task must have between 2 and 5 options")
    @Valid
    private List<TaskOptionDTO> options;

    public NewSingleChoiceTaskDTO() {}

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getStatement() {
        return statement;
    }

    public void setStatement(String statement) {
        this.statement = statement;
    }

    public Integer getOrder() {
        return order;
    }

    public void setOrder(Integer order) {
        this.order = order;
    }

    public List<TaskOptionDTO> getOptions() {
        return options;
    }

    public void setOptions(List<TaskOptionDTO> options) {
        this.options = options;
    }
}
