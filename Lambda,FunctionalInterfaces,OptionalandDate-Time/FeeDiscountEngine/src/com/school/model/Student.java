
package com.school.model;

public class Student {

    private final int studentId;
    private final String name;
    private final boolean sibling;
    private final boolean scholarshipEligible;

    public Student(int studentId, String name,
                   boolean sibling, boolean scholarshipEligible) {

        this.studentId = studentId;
        this.name = name;
        this.sibling = sibling;
        this.scholarshipEligible = scholarshipEligible;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public boolean hasSibling() {
        return sibling;
    }

    public boolean isScholarshipEligible() {
        return scholarshipEligible;
    }

    @Override
    public String toString() {
        return "Student ID: " + studentId
                + ", Name: " + name
                + ", Sibling: " + sibling
                + ", Scholarship: " + scholarshipEligible;
    }
}
