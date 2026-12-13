package org.example.llm05.structuredOutput;

import java.util.List;

public record EmployeeDto(String name, String role, int experience, List<String> skills) {
}
