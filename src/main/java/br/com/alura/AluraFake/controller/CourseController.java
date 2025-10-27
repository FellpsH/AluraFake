package br.com.alura.AluraFake.controller;

import br.com.alura.AluraFake.dto.NewCourseDTO;
import br.com.alura.AluraFake.dto.CourseListItemDTO;    
import br.com.alura.AluraFake.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/course")
public class CourseController {


    private final CourseService courseService;
    @Autowired
    public CourseController(CourseService courseService){
        this.courseService = courseService;
    }

    @PostMapping("/new")
    public ResponseEntity<CourseListItemDTO> createCourse(@Valid @RequestBody NewCourseDTO newCourse) {
        return courseService.createCourse(newCourse);
    }

    @GetMapping("/all")
    public ResponseEntity<List<CourseListItemDTO>> listAllCourses() {
        return courseService.listAllCourses();
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<CourseListItemDTO> publishCourse(@PathVariable("id") Long id) {
        return courseService.publishCourse(id);
    }

}
