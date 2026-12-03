package com.mycompany.softwareproject;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ReliabilityTest {

    static final int TOTAL_REQUESTS = 120;
    static final long DELAY_MS = 5000;
    static final double MTTR_MINUTES = 2.0;
    static final String PDF_FILENAME = "reliability_report.pdf";

    public static void main(String[] args) {

        System.out.println(
                "Starting Reliability Simulation: 120 Requests"
        );

        Random random = new Random();
        List<String> log = new ArrayList<>();

        int failures = 0;
        int successes = 0;

        long startTime = System.currentTimeMillis();

        for (int i = 1; i <= TOTAL_REQUESTS; i++) {

            long reqStart = System.nanoTime();

            String operation;
            String result;
            String reason = "";

            int choice = random.nextInt(10);

            if (choice < 3) {
                operation = "ADD SCHEDULE";
            } else if (choice < 5) {
                operation = "VIEW SCHEDULES";
            } else {
                operation = "MAKE RESERVATION";
            }

            // Simulated failure: approximately 10% probability.
            if (choice == 9) {
                result = "FAIL";
                reason = "Simulated failure";
                failures++;
            } else {
                result = "SUCCESS";
                successes++;
            }

            long reqEnd = System.nanoTime();
            double durationMs =
                    (reqEnd - reqStart) / 1_000_000.0;

            String logEntry = String.format(
                    "%-18s | %-7s | Request #%03d | %.2f ms",
                    operation, result, i, durationMs
            );

            log.add(logEntry);

            System.out.println(
                    "Request " + i + "/" + TOTAL_REQUESTS
                            + " -> " + result
                            + (reason.isEmpty() ? "" : " (" + reason + ")")
            );

            if (i < TOTAL_REQUESTS) {
                try {
                    Thread.sleep(DELAY_MS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println(
                            "Test interrupted. Report will be generated."
                    );
                    break;
                }
            }
        }

        long endTime = System.currentTimeMillis();

        double totalTimeMinutes =
                (endTime - startTime) / 60000.0;

        double totalTimeHours = totalTimeMinutes / 60.0;

        int completedRequests = successes + failures;

        double pofod = completedRequests > 0
                ? (double) failures / completedRequests
                : 0.0;

        double rocof = totalTimeHours > 0
                ? failures / totalTimeHours
                : 0.0;

        // This is only an estimate under a stated convention,
        // not a directly measured time between failures.
        double mtbf = failures > 0
                ? totalTimeMinutes / failures
                : Double.NaN;

        // Availability is estimated using assumed MTTR and
        // the estimated MTBF, not measured downtime.
        double availability = failures > 0
                ? (mtbf / (mtbf + MTTR_MINUTES)) * 100.0
                : Double.NaN;

        System.out.println("\n===== SIMULATION RESULTS =====");
        System.out.println("Completed requests : " + completedRequests);
        System.out.println("Successful requests: " + successes);
        System.out.println("Simulated failures : " + failures);

        System.out.printf(
                "Elapsed time       : %.4f hours (%.2f minutes)%n",
                totalTimeHours, totalTimeMinutes
        );
        

System.out.printf("POFOD              : %.4f (%.2f%%)%n",
                pofod, pofod * 100.0);

        System.out.printf(
                "ROCOF              : %.4f failures/hour%n", rocof
        );

        if (Double.isNaN(mtbf)) {
            System.out.println("MTBF               : Not estimated");
            System.out.println("Availability       : Not estimated");
        } else {
            System.out.printf("Estimated MTBF     : %.2f minutes%n", mtbf);
            System.out.printf(
                    "Estimated Availability: %.2f%%%n", availability
            );
        }

        System.out.printf(
                "Assumed MTTR       : %.2f minutes%n", MTTR_MINUTES
        );

        List<String> report = new ArrayList<>();

        report.add("RELIABILITY SIMULATION REPORT");
        report.add("Date: " + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        ));
        report.add("Test type: Random simulation, not actual application testing");
        report.add("Failure assumption: 10% probability per request");
        report.add("Assumed MTTR: " + MTTR_MINUTES + " minutes");
        report.add("-----------------------------------------------");
        report.add("Completed requests : " + completedRequests);
        report.add("Successful requests: " + successes);
        report.add("Simulated failures : " + failures);
        report.add(String.format(
                "Elapsed time       : %.4f hours (%.2f minutes)",
                totalTimeHours, totalTimeMinutes
        ));
        report.add(String.format("POFOD              : %.4f (%.2f%%)",
                pofod, pofod * 100.0));
        report.add(String.format(
                "ROCOF              : %.4f failures/hour", rocof
        ));

        if (Double.isNaN(mtbf)) {
            report.add("MTBF: Not estimated because no failures occurred.");
            report.add("Availability: Not estimated.");
        } else {
            report.add(String.format(
                    "Estimated MTBF     : %.2f minutes", mtbf
            ));
            report.add(String.format(
                    "Estimated Availability: %.2f%%", availability
            ));
        }

        report.add("-----------------------------------------------");
        report.add("DETAILED LOG");
        report.addAll(log);

        try {
            writePdf(PDF_FILENAME, report);
            System.out.println("\nPDF saved to: " + PDF_FILENAME);
        } catch (IOException e) {
            System.err.println(
                    "Could not generate PDF: " + e.getMessage()
            );
        }
    }

    static void writePdf(String path, List<String> lines)
            throws IOException {

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();

        put(out, "%PDF-1.4\n");

        offsets.add(out.size());
        put(out,
                "1 0 obj\n"
                + "<< /Type /Catalog /Pages 2 0 R >>\n"
                + "endobj\n"
        );

        int perPage = 45;
        int pageCount = Math.max(
                1, (int) Math.ceil((double) lines.size() / perPage)
        );

        StringBuilder kids = new StringBuilder();

        for (int p = 0; p < pageCount; p++) {
            kids.append(3 + p * 2).append(" 0 R ");
        }

        offsets.add(out.size());
        put(out,
                "2 0 obj\n"
                + "<< /Type /Pages /Kids [" + kids
                + "] /Count " + pageCount + " >>\n"
                + "endobj\n"
        );

        for (int p = 0; p < pageCount; p++) {

            int pageObject = 3 + p * 2;
            int contentObject = pageObject + 1;

            offsets.add(out.size());
            put(out,
                    pageObject + " 0 obj\n"+ "<< /Type /Page /Parent 2 0 R "
                    + "/MediaBox [0 0 595 842] "
                    + "/Contents " + contentObject + " 0 R "
                    + "/Resources << /Font << /F1 "
                    + "<< /Type /Font /Subtype /Type1 "
                    + "/BaseFont /Courier >> >> >> >>\n"
                    + "endobj\n"
            );

            StringBuilder content =
                    new StringBuilder("BT /F1 9 Tf 50 800 Td 15 TL\n");

            int start = p * perPage;
            int end = Math.min(lines.size(), start + perPage);

            for (int j = start; j < end; j++) {
                String line = lines.get(j);

                if (line.length() > 95) {
                    line = line.substring(0, 95);
                }

                content.append("(")
                        .append(esc(line))
                        .append(") Tj T*\n");
            }

            content.append("ET\n");

            byte[] stream = content.toString().getBytes(
                    StandardCharsets.ISO_8859_1
            );

            offsets.add(out.size());

            put(out,
                    contentObject + " 0 obj\n"
                    + "<< /Length " + stream.length + " >>\n"
                    + "stream\n"
            );

            out.write(stream);
            put(out, "\nendstream\nendobj\n");
        }

        int xrefOffset = out.size();

        put(out, "xref\n0 " + (offsets.size() + 1) + "\n");
        put(out, "0000000000 65535 f \n");

        for (int offset : offsets) {
            put(out, String.format("%010d 00000 n \n", offset));
        }

        put(out,
                "trailer\n"
                + "<< /Size " + (offsets.size() + 1)
                + " /Root 1 0 R >>\n"
                + "startxref\n" + xrefOffset + "\n"
                + "%%EOF"
        );

        try (FileOutputStream file = new FileOutputStream(path)) {
            file.write(out.toByteArray());
        }
    }

    static void put(ByteArrayOutputStream out, String text)
            throws IOException {

        out.write(text.getBytes(StandardCharsets.ISO_8859_1));
    }

    static String esc(String text) {

        StringBuilder result = new StringBuilder();

        for (char c : text.toCharArray()) {
            
           
            if (c == '(' || c == ')' || c == '\\'){
                result.append('\\');
            }

            result.append(c);
        }

        return result.toString();
    }
}
                    

