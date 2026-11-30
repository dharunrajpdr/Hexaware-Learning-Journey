
package com.school;

import com.school.model.Student;
import com.school.model.FeeDetails;
import com.school.service.FeeService;
import com.school.service.ProceduralFeeService;
import com.school.service.RefactoredFeeService;
import com.school.utility.MethodReferenceDemo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class Main {

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println("        SCHOOL FEE AND DISCOUNT ENGINE");
        System.out.println("==========================================");

        List<Student> students = createStudents();

        FeeService feeService = new FeeService();

        // TASK 1: Custom Functional Interface
        demonstrateDiscountRules(feeService);

        // TASK 2: Function chaining
        feeService.demonstrateAndThen();
        feeService.demonstrateCompose();

        // TASK 3: Procedural vs Refactored
        demonstrateRefactoring(students);

        // TASK 4: Four method references
        MethodReferenceDemo.demonstrate();

        // TASK 5: Optional usage
        demonstrateOptional(students);

        // Date-Time API and final fee calculation
        demonstrateFeeCalculation(students, feeService);
    }

    // --------------------------------------------
    // SAMPLE STUDENT DATA
    // --------------------------------------------

    private static List<Student> createStudents() {

        List<Student> students = new ArrayList<>();

        students.add(new Student(
                101, "Arun", true, true
        ));

        students.add(new Student(
                102, "Bala", false, true
        ));

        students.add(new Student(
                103, "Charan", true, false
        ));

        return students;
    }

    // --------------------------------------------
    // TASK 1: FUNCTIONAL INTERFACE
    // --------------------------------------------

    private static void demonstrateDiscountRules(
            FeeService feeService) {

        System.out.println("\n========== TASK 1: DISCOUNT RULES ==========");

        System.out.println("Three discount rules configured:");

        feeService.earlyBirdDiscount()
                .displayRule("Early Bird - 10%");

        feeService.siblingDiscount()
                .displayRule("Sibling - 5%");

        feeService.scholarshipDiscount()
                .displayRule("Scholarship - 15%");
    }

    // --------------------------------------------
    // TASK 3: PROCEDURAL VS REFACTORED
    // --------------------------------------------

    private static void demonstrateRefactoring(
            List<Student> students) {

        System.out.println("\n========== TASK 3: REFACTORING ==========");

        Student student = students.get(0);
        double originalFee = 50000.0;

        ProceduralFeeService oldService =
                new ProceduralFeeService();

        RefactoredFeeService newService =
                new RefactoredFeeService();

        double oldFee =
                oldService.calculateFee(student, originalFee);

        double newFee =
                newService.calculateFee(student, originalFee);

        System.out.printf("Original fee: %.2f%n", originalFee);
        System.out.printf("Procedural result: %.2f%n", oldFee);
        System.out.printf("Refactored result: %.2f%n", newFee);

        System.out.println("Behaviour unchanged: "
                + (oldFee == newFee));

        System.out.println("\nStudent lookup using Optional:");

        String studentName =
                newService.getStudentName(students, 101);

        System.out.println("Student found: " + studentName);

        System.out.println("Missing student: "
                + newService.getStudentName(students, 999));
    }

    // --------------------------------------------
    // TASK 5: OPTIONAL
    // --------------------------------------------

    private static void demonstrateOptional(
            List<Student> students) {

        System.out.println("\n========== TASK 5: OPTIONAL ==========");

        Optional<Student> student =
                students.stream()
                        .filter(s -> s.getStudentId() == 101)
                        .findFirst();

        // Correct: use map and orElse
        String name = student
                .map(Student::getName)
                .orElse("Unknown Student");

        System.out.println("Student name: " + name);

        // Correct: use ifPresent without calling get()
        student.ifPresent(
                s -> System.out.println(
                        "Student ID: " + s.getStudentId()
                )
        );

        // Correct: orElse provides a default value
        Optional<Student> missingStudent =
                students.stream()
                        .filter(s -> s.getStudentId() == 999)
                        .findFirst();

        System.out.println("Missing student: "
                + missingStudent.map(Student::getName)
                        .orElse("Not found"));
    }

    // --------------------------------------------
    // DATE-TIME API AND FINAL FEE CALCULATION
    // --------------------------------------------

    private static void demonstrateFeeCalculation(
            List<Student> students, FeeService feeService) {

        System.out.println("\n========== DATE-TIME AND FINAL FEES ==========");

        LocalDate admissionDate =
                LocalDate.of(2026, 12, 15);

        LocalDate deadline =
                LocalDate.of(2026, 12, 31);

        System.out.println("Admission date: " + admissionDate);
        System.out.println("Early bird deadline: " + deadline);

        for (Student student : students) {

            FeeDetails details = new FeeDetails(
                    student,
                    50000.0,
                    admissionDate
            );

            double finalFee =
                    feeService.calculateFee(details);

            System.out.printf(
                    "Final fee for %-8s: Rs. %.2f%n",
                    student.getName(),
                    finalFee
            );
        }
    }
}
