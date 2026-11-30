
package com.school.service;

import com.school.functional.DiscountRule;
import com.school.model.FeeDetails;

import java.time.LocalDate;
import java.util.function.Function;

public class FeeService {

    private static final double EARLY_BIRD_RATE = 0.10;
    private static final double SIBLING_RATE = 0.05;
    private static final double SCHOLARSHIP_RATE = 0.15;

    private static final LocalDate EARLY_BIRD_DEADLINE =
            LocalDate.of(2026, 12, 31);

    // 10% Early-bird discount
    public DiscountRule earlyBirdDiscount() {

        return fee -> fee - (fee * EARLY_BIRD_RATE);
    }

    // 5% Sibling discount
    public DiscountRule siblingDiscount() {

        return fee -> fee - (fee * SIBLING_RATE);
    }

    // 15% Scholarship discount
    public DiscountRule scholarshipDiscount() {

        return fee -> fee - (fee * SCHOLARSHIP_RATE);
    }

    // Calculate fee with applicable discounts
    public double calculateFee(FeeDetails details) {

        double fee = details.getOriginalFee();

        DiscountRule earlyBird = earlyBirdDiscount();
        DiscountRule sibling = siblingDiscount();
        DiscountRule scholarship = scholarshipDiscount();

        System.out.println("\nApplying discounts:");

        if (!details.getAdmissionDate().isAfter(EARLY_BIRD_DEADLINE)) {
            earlyBird.displayRule("Early Bird - 10%");
            fee = earlyBird.applyDiscount(fee);
        }

        if (details.getStudent().hasSibling()) {
            sibling.displayRule("Sibling - 5%");
            fee = sibling.applyDiscount(fee);
        }

        if (details.getStudent().isScholarshipEligible()) {
            scholarship.displayRule("Scholarship - 15%");
            fee = scholarship.applyDiscount(fee);
        }

        return fee;
    }

    // Demonstrate Function.andThen()
    public void demonstrateAndThen() {

        System.out.println("\n========== AND THEN ==========");

        Function<Double, Double> tenPercentDiscount =
                fee -> fee - fee * 0.10;

        Function<Double, Double> fivePercentDiscount =
                fee -> fee - fee * 0.05;

        Function<Double, Double> combined =
                tenPercentDiscount.andThen(fivePercentDiscount);

        double result = combined.apply(10000.0);

        System.out.println("Original fee: 10000.00");
        System.out.println("10% discount applied first");
        System.out.println("5% discount applied second");
        System.out.printf("Final fee: %.2f%n", result);
    }

    // Demonstrate Function.compose()
    public void demonstrateCompose() {

        System.out.println("\n========== COMPOSE ==========");

        Function<Double, Double> tenPercentDiscount =
                fee -> fee - fee * 0.10;

        Function<Double, Double> fivePercentDiscount =
                fee -> fee - fee * 0.05;

        Function<Double, Double> combined =
                tenPercentDiscount.compose(fivePercentDiscount);

        double result = combined.apply(10000.0);

        System.out.println("Original fee: 10000.00");
        System.out.println("5% discount applied first");
        System.out.println("10% discount applied second");
        System.out.printf("Final fee: %.2f%n", result);
    }
}
