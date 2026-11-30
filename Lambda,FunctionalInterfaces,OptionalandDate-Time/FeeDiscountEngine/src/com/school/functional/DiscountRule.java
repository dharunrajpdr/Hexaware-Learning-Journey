
package com.school.functional;

@FunctionalInterface
public interface DiscountRule {

    double applyDiscount(double fee);

    default void displayRule(String ruleName) {
        System.out.println("Applying discount: " + ruleName);
    }
}
