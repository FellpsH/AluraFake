package br.com.alura.AluraFake.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "task_option")
public class TaskOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String text;

    @Column(nullable = false)
    private Boolean correct;

    @ManyToOne(optional = false)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @Deprecated
    protected TaskOption() {}

    public TaskOption(String text, Boolean correct) {
        this.text = text;
        this.correct = correct;
    }

    // Package-private para ser usado apenas pelas Tasks
    void setTask(Task task) {
        this.task = task;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public Boolean isCorrect() {
        return correct;
    }

    public Task getTask() {
        return task;
    }
}