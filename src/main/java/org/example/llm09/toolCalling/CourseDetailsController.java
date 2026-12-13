package org.example.llm09.toolCalling;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class CourseDetailsController {

    @Autowired
    private CourseAssistance courseAssistance;

    @GetMapping("/course-details")
    public String getCourseDetails(@RequestParam String memoryId, @RequestParam String message) {
        return courseAssistance.provideCourseDetails(memoryId, message);
    }
}