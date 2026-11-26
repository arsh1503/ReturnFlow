package member3;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

/**
 * Feature 3 - Audit Report Export.
 * Writes ReturnFlow_Audit_Report.txt using FileWriter + BufferedWriter
 * (Syllabus: File Handling with try-with-resources).
 */
public class AuditReportExporter {

    public static final String DEFAULT_FILE_NAME = "ReturnFlow_Audit_Report.txt";

    private static final int WIDTH = 118;

    /** Writes the report and returns the file that was created. */
    public File export(List<ReturnRecord> returns, List<FraudAlertRecord> alerts,
                       AnalyticsSummary summary, String fileName) throws IOException {

        File file = new File(fileName);

        // try-with-resources closes (and flushes) the writer even if an error happens
        try (BufferedWriter out = new BufferedWriter(new FileWriter(file))) {

            writeHeader(out);

            writeSection(out, "SECTION 1 - SUMMARY");
            for (String line : summary.summaryLines()) {
                writeLine(out, line);
            }

            writeSection(out, "SECTION 2 - RETURN LOG");
            writeReturnTable(out, returns);

            writeSection(out, "SECTION 3 - FRAUD ALERT LOG");
            writeAlertTable(out, alerts);

            writeLine(out, "");
            writeLine(out, Fmt.line('=', WIDTH));
            writeLine(out, "END OF REPORT");
            writeLine(out, Fmt.line('=', WIDTH));

        } catch (java.io.UncheckedIOException e) {
            throw e.getCause();     // unwrap the exception thrown inside a stream lambda
        }

        return file;
    }

    // ------------------------------------------------------------------

    private void writeHeader(BufferedWriter out) throws IOException {

        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        writeLine(out, Fmt.line('=', WIDTH));
        writeLine(out, "RETURNFLOW - AUDIT REPORT");
        writeLine(out, "Returns, Refunds & Reverse Logistics Management System");
        writeLine(out, "Generated on : " + time);
        writeLine(out, "Note         : Refunds are simulated; no real financial transactions occur.");
        writeLine(out, "               Fraud alerts assist manual review and are not proof of fraud.");
        writeLine(out, Fmt.line('=', WIDTH));
    }

    private void writeSection(BufferedWriter out, String title) throws IOException {
        writeLine(out, "");
        writeLine(out, Fmt.line('-', WIDTH));
        writeLine(out, title);
        writeLine(out, Fmt.line('-', WIDTH));
    }

    private void writeReturnTable(BufferedWriter out, List<ReturnRecord> returns) throws IOException {

        if (returns.isEmpty()) {
            writeLine(out, "No return requests recorded.");
            return;
        }

        String fmt = "%-6s %-18s %-20s %-4s %-11s %-10s %-10s %-13s %-12s %-4s";

        writeLine(out, String.format(fmt, "RetID", "Customer", "Product", "Qty", "Date",
                "Status", "Condition", "Refund (Rs.)", "Deduct (Rs.)", "Flag"));
        writeLine(out, Fmt.line('-', WIDTH));

        // sorted() with a Comparator, then forEach - Streams on the report data
        returns.stream()
                .sorted(Comparator.comparingInt(ReturnRecord::getReturnId))
                .map(r -> String.format(fmt,
                        r.getReturnId(),
                        Fmt.cut(r.getCustomerName(), 18),
                        Fmt.cut(r.getProductName(), 20),
                        r.getQuantityRequested(),
                        Fmt.date(r.getRequestDate()),
                        r.getStatus(),
                        Fmt.orDash(r.getInspectionCondition()),
                        r.isRefundPaid() ? String.format("%,.2f", r.getRefundAmount()) : "-",
                        r.getDeduction() > 0 ? String.format("%,.2f", r.getDeduction()) : "-",
                        r.getFraudAlertCount() > 0 ? "YES" : "-"))
                .forEach(line -> writeLineUnchecked(out, line));

        writeLine(out, "");
        writeLine(out, "Refund/Deduct columns show only refunds that have been paid out.");
    }

    private void writeAlertTable(BufferedWriter out, List<FraudAlertRecord> alerts) throws IOException {

        if (alerts.isEmpty()) {
            writeLine(out, "No fraud alerts recorded.");
            return;
        }

        String fmt = "%-8s %-18s %-6s %-26s %-11s %-10s %s";

        writeLine(out, String.format(fmt, "AlertID", "Customer", "RetID", "Rule", "Date", "Status", "Admin remarks"));
        writeLine(out, Fmt.line('-', WIDTH));

        alerts.forEach(a -> writeLineUnchecked(out, String.format(fmt,
                a.getAlertId(),
                Fmt.cut(a.getCustomerName(), 18),
                a.getReturnId(),
                Fmt.cut(a.getRuleType(), 26),
                Fmt.date(a.getAlertDate()),
                a.getAlertStatus(),
                Fmt.cut(a.getAdminRemarks(), 30))));
    }

    private void writeLine(BufferedWriter out, String text) throws IOException {
        out.write(text);
        out.newLine();
    }

    /** Lambdas cannot throw checked exceptions, so wrap IOException for use inside forEach. */
    private void writeLineUnchecked(BufferedWriter out, String text) {
        try {
            writeLine(out, text);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
