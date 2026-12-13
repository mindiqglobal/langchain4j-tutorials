package org.example.llm17.courseAssistanceProject;

import java.util.Scanner;

public class CourseAssistanceMain {
    public static void main(String[] args) {
        try(Scanner scanner = new Scanner(System.in)) {
            CourseSupportService service = new CourseSupportService();

            System.out.println("====================================");
            System.out.println("    AI Course Support Supervisor    ");
            System.out.println("====================================");

            while(true){
                System.out.print("Student: ");
                String question = scanner.nextLine();
                try{
                    String response = service.ask(question);
                    System.out.println("AI Assistance: " + response);

                }
                catch(Exception e){
                    System.err.println("Error occurred while processing the request.");
                }
            }
        }
    }
}
