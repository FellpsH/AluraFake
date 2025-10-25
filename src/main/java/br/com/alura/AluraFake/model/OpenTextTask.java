package br.com.alura.AluraFake.model;

import br.com.alura.AluraFake.model.type.QuestionType;

import jakarta.persistence.Entity;
import jakarta.persistence.DiscriminatorValue;

@Entity
@DiscriminatorValue("OPEN_TEXT")
public class OpenTextTask extends Task {
    @Deprecated
    protected OpenTextTask() {
        super();
    }

    public OpenTextTask(String statement, Integer order, Course course) {
        super(statement, order, course);
    }

    @Override
    public QuestionType getType() {
        return QuestionType.OPEN_TEXT;
    }

}
