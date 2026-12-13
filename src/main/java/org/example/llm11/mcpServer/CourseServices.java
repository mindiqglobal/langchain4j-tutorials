package org.example.llm11.mcpServer;

public class CourseServices {

    //Tool 1: return the list of courses
    public String listCourses() {
        return "Available courses: Java, Python, DevOPs";
    }

    //Tool 2: return the price of a specific course
    public String getCoursePrices(String courseName) {
        return switch (courseName.toLowerCase()) {
            case "java"-> "Java course price: 3000 INR";
            case "python"-> "Python course price: 2500 INR";
            case "devops"-> "DevOps course price: 4000 INR";
            default-> "Course not found.";
        };
    }

    //Tool 3: return the duration of a specific course
    public String getCourseDuration(String courseName) {
        return switch (courseName.toLowerCase()) {
            case "java"-> "Java course duration: 3 months";
            case "python"-> "Python course duration: 2 months";
            case "devops"-> "DevOps course duration: 4 months";
            default-> "Course not found.";
        };
    }
}