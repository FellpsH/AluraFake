package br.com.alura.AluraFake.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;

import br.com.alura.AluraFake.model.type.QuestionType;

@Entity
@DiscriminatorValue("SINGLE_CHOICE")
public class SingleChoiceTask extends Task {
    
    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TaskOption> options = new ArrayList<>();

    @Deprecated
    protected SingleChoiceTask() {
        super();
    }

    public SingleChoiceTask(String statement, Integer order, Course course, List<TaskOption> options) {
        super(statement, order, course);
        this.options = options;
        // Associa as opções a esta task
        options.forEach(option -> option.setTask(this));
    }

    @Override
    public QuestionType getType() {
        return QuestionType.SINGLE_CHOICE;
    }

    public List<TaskOption> getOptions() {
        return options;
    }
}
