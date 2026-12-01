
package com.payment.utility;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class InputFileGenerator {

    public static void generate(String filePath) throws IOException {

        File file = new File(filePath);

        File parent = file.getParentFile();

        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        String[] modes = {
            "UPI", "CARD", "NETBANKING", "CASH"
        };

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(file))) {

            writer.write("paymentId,customer,paymentMode,amount,status");
            writer.newLine();

            for (int i = 1; i <= 200; i++) {

                String paymentId = String.format("P%04d", i);

                String customer = "Customer" + i;

                String mode = modes[(i - 1) % modes.length];

                String amount;

                // Invalid numeric amount: 10 records
                if (i % 20 == 0) {
                    amount = "ABC";

                // Negative amount: 10 records
                } else if (i % 20 == 1) {
                    amount = "-500";

                } else {
                    amount = String.valueOf(1000 + (i * 10));
                }

                // Create duplicate payment IDs
                if (i == 50 || i == 100 || i == 150) {
                    paymentId = "P0002";
                }

                String status = "SUCCESS";

                String row = paymentId + ","
                        + customer + ","
                        + mode + ","
                        + amount + ","
                        + status;

                writer.write(row);
                writer.newLine();
            }
        }

        System.out.println("200 payment records generated.");
    }
}
