
package com.school.utility;

import com.school.model.Student;

import java.util.Optional;

public class OptionalUsageDemo {

    // MISUSE 1: Optional as a class field
    // Avoid this design:
    //
    // private Optional<Student> student;
    //
    // Prefer storing Student directly, allowing it to be null
    // only when necessary, and returning Optional from lookup methods.

    // MISUSE 2: Optional as a method parameter
    // Avoid:
    //
    // public void display(Optional<Student> student) { }
    //
    // Prefer:
    public static void displayStudent(Student student) {

        if (student != null) {
            System.out.println("Student: " + student.getName());
        } else {
            System.out.println("Student not available");
        }
    }

    public static void demonstrate(Student student) {

        System.out.println("\n========== OPTIONAL MISUSE AND CORRECT USAGE ==========");

        Optional<Student> optionalStudent =
                Optional.ofNullable(student);

        // MISUSE 3: isPresent() followed by get()
        //
        // if (optionalStudent.isPresent()) {
        //     Student s = optionalStudent.get();
        //     System.out.println(s.getName());
        // }

        // CORRECT: Use ifPresent()
        optionalStudent.ifPresent(
                s -> System.out.println(
                        "Using ifPresent(): " + s.getName()
                )
        );

        // CORRECT: Use map() and orElse()
        String name = optionalStudent
                .map(Student::getName)
                .orElse("Unknown Student");

        System.out.println("Using map() and orElse(): " + name);
    }
}
