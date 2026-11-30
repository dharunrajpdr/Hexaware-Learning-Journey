
package com.school.service;

import com.school.model.Student;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class RefactoredFeeService {

    // Find student using Stream and Optional
    public Optional<Student> findStudentById(
            List<Student> students, int studentId) {

        return students.stream()
                .filter(student -> student.getStudentId() == studentId)
                .findFirst();
    }

    // Calculate fee using lambda expressions
    public double calculateFee(Student student, double fee) {

        Predicate<Student> hasSibling =
                Student::hasSibling;

        Predicate<Student> hasScholarship =
                Student::isScholarshipEligible;

        if (hasSibling.test(student)) {
            fee = fee * 0.95;
        }

        if (hasScholarship.test(student)) {
            fee = fee * 0.85;
        }

        return fee;
    }

    // Correct Optional usage
    public String getStudentName(
            List<Student> students, int studentId) {

        return findStudentById(students, studentId)
                .map(Student::getName)
                .orElse("Student not found");
    }
}
