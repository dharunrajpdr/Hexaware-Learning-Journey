
package com.payment.utility;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class AuditWriter implements AutoCloseable {

    private final BufferedWriter writer;

    public AuditWriter(String filePath) throws IOException {

        writer = new BufferedWriter(
                new FileWriter(filePath)
        );
    }

    public void write(String message) throws IOException {

        writer.write(message);
        writer.newLine();
        writer.flush();
    }

    @Override
    public void close() throws IOException {

        writer.close();

        System.out.println(
                "AuditWriter closed first."
        );
    }
}
