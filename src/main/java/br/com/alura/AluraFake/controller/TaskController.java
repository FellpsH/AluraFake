package br.com.alura.AluraFake.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.alura.AluraFake.service.TaskService;
import br.com.alura.AluraFake.dto.NewOpenTextTaskDTO;
import br.com.alura.AluraFake.dto.NewSingleChoiceTaskDTO;
import br.com.alura.AluraFake.dto.NewMultipleChoiceTaskDTO;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/task")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/new/opentext")
    public ResponseEntity<Void> createOpenTextTask(@Valid @RequestBody NewOpenTextTaskDTO dto) {
        taskService.createOpenTextTask(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/new/singlechoice")
    public ResponseEntity<Void> createSingleChoiceTask(@Valid @RequestBody NewSingleChoiceTaskDTO dto) {
        taskService.createSingleChoiceTask(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/new/multiplechoice")
    public ResponseEntity<Void> createMultipleChoiceTask(@Valid @RequestBody NewMultipleChoiceTaskDTO dto) {
        taskService.createMultipleChoiceTask(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

}