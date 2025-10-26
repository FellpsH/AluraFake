package br.com.alura.AluraFake.dto;

import java.util.List;

public class InstructorReportDTO {
    
    private Long instructorId;
    private String instructorName;
    private List<CourseReportItemDTO> courses;
    private Long totalPublishedCourses;

    public InstructorReportDTO(Long instructorId, String instructorName, 
                               List<CourseReportItemDTO> courses, 
                               Long totalPublishedCourses) {
        this.instructorId = instructorId;
        this.instructorName = instructorName;
        this.courses = courses;
        this.totalPublishedCourses = totalPublishedCourses;
    }

    public Long getInstructorId() {
        return instructorId;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public List<CourseReportItemDTO> getCourses() {
        return courses;
    }

    public Long getTotalPublishedCourses() {
        return totalPublishedCourses;
    }
}
