
package com.school.model;

import java.time.LocalDate;

public class FeeDetails {

    private final Student student;
    private final double originalFee;
    private final LocalDate admissionDate;

    public FeeDetails(Student student, double originalFee,
                      LocalDate admissionDate) {

        this.student = student;
        this.originalFee = originalFee;
        this.admissionDate = admissionDate;
    }

    public Student getStudent() {
        return student;
    }

    public double getOriginalFee() {
        return originalFee;
    }

    public LocalDate getAdmissionDate() {
        return admissionDate;
    }
}
