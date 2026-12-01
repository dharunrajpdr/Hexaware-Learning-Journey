
package com.payment;

import com.payment.service.PaymentFileProcessor;
import com.payment.utility.InputFileGenerator;

import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println("       PAYMENT FILE INGESTION SYSTEM");
        System.out.println("==========================================");

        String inputPath = "input/payments.csv";
        String outputPath = "output";

        try {

            // Generate 200 sample payment records
            InputFileGenerator.generate(inputPath);

            // Process the payment file
            PaymentFileProcessor processor =
                    new PaymentFileProcessor();

            processor.processFile(inputPath, outputPath);

            System.out.println("\n========== FINAL RESULT ==========");

            System.out.println(
                    "Total valid payments: "
                            + processor.getValidCount()
            );

            System.out.println(
                    "Total rejected payments: "
                            + processor.getRejectedCount()
            );

            System.out.println(
                    "\nAll output files generated successfully."
            );

        } catch (IOException e) {

            System.out.println(
                    "File processing error: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}
