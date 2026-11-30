
package com.school.service;

import com.school.model.Student;

public class ProceduralFeeService {

    // Traditional procedural implementation
    public double calculateFee(Student student, double fee) {

        if (student.hasSibling()) {
            fee = fee - (fee * 0.05);
        }

        if (student.isScholarshipEligible()) {
            fee = fee - (fee * 0.15);
        }

        return fee;
    }
}
