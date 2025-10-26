package br.com.alura.AluraFake.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;

public class TaskOptionDTO {

    @NotBlank(message = "Option text is required")
    @Length(min = 4, max = 80, message = "Option text must be between 4 and 80 characters")
    private String option;

    @NotNull(message = "isCorrect field is required")
    private Boolean isCorrect;

    public TaskOptionDTO() {}

    public TaskOptionDTO(String option, Boolean isCorrect) {
        this.option = option;
        this.isCorrect = isCorrect;
    }

    public String getOption() {
        return option;
    }

    public void setOption(String option) {
        this.option = option;
    }

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }
}
