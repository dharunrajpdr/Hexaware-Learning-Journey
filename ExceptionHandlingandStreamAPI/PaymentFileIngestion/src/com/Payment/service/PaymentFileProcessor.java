
package com.payment.service;

import com.payment.exception.*;
import com.payment.model.Payment;
import com.payment.utility.AuditWriter;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class PaymentFileProcessor {

    private final List<Payment> validPayments =
            new ArrayList<>();

    private final List<ErrorRecord> errors =
            new ArrayList<>();

    private final Set<String> paymentIds =
            new HashSet<>();

    // ------------------------------------------
    // ERROR RECORD
    // ------------------------------------------

    private static class ErrorRecord {

        private final String paymentId;
        private final String errorType;
        private final String message;
        private final String causeType;

        ErrorRecord(String paymentId, String errorType,
                    String message, String causeType) {

            this.paymentId = paymentId;
            this.errorType = errorType;
            this.message = message;
            this.causeType = causeType;
        }

        public String getPaymentId() {
            return paymentId;
        }

        public String getErrorType() {
            return errorType;
        }

        public String getMessage() {
            return message;
        }

        public String getCauseType() {
            return causeType;
        }
    }

    // ------------------------------------------
    // CLOSE-TRACKING BUFFERED READER
    // ------------------------------------------

    private static class CloseTrackingBufferedReader
            extends BufferedReader {

        CloseTrackingBufferedReader(String filePath)
                throws IOException {

            super(new FileReader(filePath));
        }

        @Override
        public void close() throws IOException {

            super.close();

            System.out.println(
                    "BufferedReader closed second."
            );
        }
    }

    // ------------------------------------------
    // READ AND PROCESS CSV
    // ------------------------------------------

    public void processFile(String inputPath,
                            String outputDirectory)
            throws IOException {

        File outputFolder = new File(outputDirectory);

        if (!outputFolder.exists()) {
            outputFolder.mkdirs();
        }

        File auditFile = new File(
                outputFolder, "audit.log"
        );

        System.out.println("\n========== READING PAYMENT FILE ==========");

        /*
         * Resources close in reverse declaration order:
         * 1. AuditWriter
         * 2. BufferedReader
         */

        try (BufferedReader reader =
                     new CloseTrackingBufferedReader(inputPath);

             AuditWriter audit =
                     new AuditWriter(auditFile.getPath())) {

            String line = reader.readLine();

            int rowNumber = 1;

            while ((line = reader.readLine()) != null) {

                rowNumber++;

                processRow(line, rowNumber, audit);
            }

            audit.write(
                    "File processing completed. Rows processed: "
                            + (rowNumber - 1)
            );
        }

        System.out.println("\nTotal valid payments: "
                + validPayments.size());

        System.out.println("Total rejected payments: "
                + errors.size());

        writeOutputFiles(outputDirectory);

        generateErrorSummary(outputDirectory);

        generateModeSummary();
    }

    // ------------------------------------------
    // PROCESS INDIVIDUAL ROW
    // ------------------------------------------

    private void processRow(String line, int rowNumber,
                            AuditWriter audit)
            throws IOException {

        String paymentId = "UNKNOWN";

        try {

            String[] data = line.split(",", -1);

            if (data.length != 5) {
                throw new ValidationException(
                        "Invalid CSV column count"
                );
            }

            paymentId = data[0].trim();

            String customer = data[1].trim();

            String mode = data[2].trim().toUpperCase();

            double amount = parseAmount(data[3].trim());

            String status = data[4].trim();

            if (paymentId.isEmpty() || customer.isEmpty()) {
                throw new ValidationException(
                        "Payment ID or customer is empty"
                );
            }

            if (!Arrays.asList(
                    "UPI", "CARD", "NETBANKING", "CASH"
            ).contains(mode)) {

                throw new ValidationException(
                        "Invalid payment mode: " + mode
                );
            }

            // Duplicate payment ID validation
            if (!paymentIds.add(paymentId)) {

                throw new ReconciliationException(
                        "Duplicate payment ID: " + paymentId
                );
            }

            Payment payment = new Payment(
                    paymentId,
                    customer,
                    mode,
                    amount,
                    status
            );

            validPayments.add(payment);

            audit.write(
                    "SUCCESS: Row " + rowNumber
                            + " | " + paymentId
            );

        } catch (InvalidAmountException e) {

            recordError(
                    paymentId, e, audit, rowNumber
            );

        } catch (ValidationException e) {

            recordError(
                    paymentId, e, audit, rowNumber
            );

        } catch (ReconciliationException e) {

            recordError(
                    paymentId, e, audit, rowNumber
            );

        } catch (PaymentException e) {

            recordError(
                    paymentId, e, audit, rowNumber
            );
        }
    }

    // ------------------------------------------
    // PARSE AND VALIDATE AMOUNT
    // ------------------------------------------

    private double parseAmount(String value)
            throws InvalidAmountException {

        double amount;

        try {

            amount = Double.parseDouble(value);

        } catch (NumberFormatException e) {

            /*
             * The original NumberFormatException
             * is preserved as the cause.
             */

            throw new InvalidAmountException(
                    "Amount is not a valid number: " + value,
                    e
            );
        }

        if (amount <= 0) {

            throw new InvalidAmountException(
                    "Payment amount must be greater than zero"
            );
        }

        return amount;
    }

    // ------------------------------------------
    // RECORD ERRORS
    // ------------------------------------------

    private void recordError(String paymentId,
                             PaymentException exception,
                             AuditWriter audit,
                             int rowNumber)
            throws IOException {

        Throwable cause = exception.getCause();

        String causeType = cause == null
                ? "None"
                : cause.getClass().getSimpleName();

        ErrorRecord error = new ErrorRecord(
                paymentId,
                exception.getClass().getSimpleName(),
                exception.getMessage(),
                causeType
        );

        errors.add(error);

        audit.write(
                "REJECTED: Row " + rowNumber
                        + " | " + paymentId
                        + " | " + exception.getMessage()
        );
    }

    // ------------------------------------------
    // WRITE PROCESSED AND REJECTED FILES
    // ------------------------------------------

    private void writeOutputFiles(String outputDirectory)
            throws IOException {

        File processedFile = new File(
                outputDirectory,
                "processed-payments.csv"
        );

        File rejectedFile = new File(
                outputDirectory,
                "rejected-payments.csv"
        );

        try (BufferedWriter writer =
                     new BufferedWriter(
                             new FileWriter(processedFile))) {

            writer.write(
                    "paymentId,customer,paymentMode,amount,status"
            );

            writer.newLine();

            for (Payment payment : validPayments) {

                writer.write(
                        payment.getPaymentId() + ","
                        + payment.getCustomer() + ","
                        + payment.getPaymentMode() + ","
                        + payment.getAmount() + ","
                        + payment.getStatus()
                );

                writer.newLine();
            }
        }

        try (BufferedWriter writer =
                     new BufferedWriter(
                             new FileWriter(rejectedFile))) {

            writer.write(
                    "paymentId,errorType,message,causeType"
            );

            writer.newLine();

            for (ErrorRecord error : errors) {

                writer.write(
                        error.getPaymentId() + ","
                        + error.getErrorType() + ","
                        + error.getMessage().replace(",", " ") + ","
                        + error.getCauseType()
                );

                writer.newLine();
            }
        }

        System.out.println(
                "\nProcessed and rejected CSV files generated."
        );
    }

    // ------------------------------------------
    // STREAM API: ERROR SUMMARY
    // ------------------------------------------

    private void generateErrorSummary(String outputDirectory)
            throws IOException {

        System.out.println(
                "\n========== ERROR SUMMARY =========="
        );

        Map<String, Long> errorCounts =
                errors.stream()
                        .collect(
                                Collectors.groupingBy(
                                        ErrorRecord::getErrorType,
                                        TreeMap::new,
                                        Collectors.counting()
                                )
                        );

        Map<String, Long> causeCounts =
                errors.stream()
                        .filter(e -> !"None".equals(e.getCauseType()))
                        .collect(
                                Collectors.groupingBy(
                                        ErrorRecord::getCauseType,
                                        TreeMap::new,
                                        Collectors.counting()
                                )
                        );

        File report = new File(
                outputDirectory,
                "error-summary.txt"
        );

        try (BufferedWriter writer =
                     new BufferedWriter(
                             new FileWriter(report))) {

            writer.write("PAYMENT INGESTION ERROR SUMMARY");
            writer.newLine();
            writer.write("===============================");
            writer.newLine();

            for (Map.Entry<String, Long> entry :
                    errorCounts.entrySet()) {

                String result = entry.getKey()
                        + " : " + entry.getValue();

                System.out.println(result);
                writer.write(result);
                writer.newLine();
            }

            writer.newLine();
            writer.write("ORIGINAL CAUSE SUMMARY");
            writer.newLine();

            for (Map.Entry<String, Long> entry :
                    causeCounts.entrySet()) {

                String result = entry.getKey()
                        + " : " + entry.getValue();

                System.out.println(result);
                writer.write(result);
                writer.newLine();
            }

            writer.newLine();
            writer.write(
                    "Total rejected: " + errors.size()
            );
        }

        System.out.println(
                "\nError summary file generated."
        );
    }

    // ------------------------------------------
    // STREAM API: TOTAL AMOUNT PER PAYMENT MODE
    // ------------------------------------------

    private void generateModeSummary() {

        System.out.println(
                "\n========== PAYMENT MODE SUMMARY =========="
        );

        Map<String, Double> modeTotals =
                validPayments.stream()
                        .collect(
                                Collectors.groupingBy(
                                        Payment::getPaymentMode,
                                        TreeMap::new,
                                        Collectors.summingDouble(
                                                Payment::getAmount
                                        )
                                )
                        );

        for (Map.Entry<String, Double> entry :
                modeTotals.entrySet()) {

            System.out.printf(
                    "%-12s : Rs. %.2f%n",
                    entry.getKey(),
                    entry.getValue()
            );
        }
    }

    // ------------------------------------------
    // GETTERS FOR FINAL SUMMARY
    // ------------------------------------------

    public int getValidCount() {
        return validPayments.size();
    }

    public int getRejectedCount() {
        return errors.size();
    }
}
