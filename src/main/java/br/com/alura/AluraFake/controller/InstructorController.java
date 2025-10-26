package br.com.alura.AluraFake.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.alura.AluraFake.dto.InstructorReportDTO;
import br.com.alura.AluraFake.service.InstructorService;

@RestController
@RequestMapping("/instructor")
public class InstructorController {
    private final InstructorService instructorService;

    public InstructorController(InstructorService instructorService) {
        this.instructorService = instructorService;
    }

    @GetMapping("/{id}/courses")
    public ResponseEntity<InstructorReportDTO> getInstructorCourses(@PathVariable("id") Long id) {
        InstructorReportDTO report = instructorService.getInstructorReport(id);
        return ResponseEntity.ok(report);
    }
}
