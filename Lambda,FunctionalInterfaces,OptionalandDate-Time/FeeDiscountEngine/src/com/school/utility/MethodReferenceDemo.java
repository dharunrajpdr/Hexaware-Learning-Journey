
package com.school.utility;

import com.school.model.Student;

import java.util.function.Consumer;
import java.util.function.Function;

public class MethodReferenceDemo {

    public static void demonstrate() {

        System.out.println("\n========== FOUR TYPES OF METHOD REFERENCES ==========");

        // 1. Static method reference
        // ClassName::staticMethod
        Function<String, Integer> parseNumber =
                Integer::parseInt;

        Integer number = parseNumber.apply("101");

        System.out.println("1. Static method reference: " + number);

        // 2. Bound instance method reference
        // object::instanceMethod
        Consumer<String> printer =
                System.out::println;

        printer.accept("2. Bound instance: Hello Student");

        // 3. Unbound instance method reference
        // ClassName::instanceMethod
        Function<String, String> convertToUpperCase =
                String::toUpperCase;

        String name = convertToUpperCase.apply("arun");

        System.out.println("3. Unbound instance: " + name);

        // 4. Constructor method reference
        // ClassName::new
        Function<String, StringBuilder> createObject =
                StringBuilder::new;

        StringBuilder message =
                createObject.apply("School Fee System");

        System.out.println("4. Constructor reference: " + message);
    }
}
