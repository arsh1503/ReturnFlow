package member3;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;


public class AuditReportExporter {

    public static final String DEFAULT_FILE_NAME = "ReturnFlow_Audit_Report.txt";

   
    public File export(List<ReturnRecord> returns, List<FraudAlertRecord> alerts,
                       AnalyticsSummary summary, String fileName) throws IOException {

        File file = new File(fileName);

       
        try (BufferedWriter out = new BufferedWriter(new FileWriter(file))) {

            // ---- header ----
            writeLine(out, "=".repeat(100));
            writeLine(out, "RETURNFLOW - AUDIT REPORT");
            writeLine(out, "Returns, Refunds & Reverse Logistics Management System");
            writeLine(out, "Generated on : " + LocalDateTime.now().toString().substring(0, 19).replace('T', ' '));
            writeLine(out, "=".repeat(100));

            
            writeTitle(out, "SECTION 1 - SUMMARY");
            for (String line : summary.summaryLines()) {
                writeLine(out, line);
            }

            
            writeTitle(out, "SECTION 2 - RETURN LOG");
            writeLine(out, String.format("%-6s %-16s %-22s %-4s %-11s %-10s %-10s %-13s %s",
                    "RetID", "Customer", "Product", "Qty", "Date", "Status", "Condition",
                    "Refund (Rs.)", "Deduct (Rs.)"));
            writeLine(out, "-".repeat(100));

            for (ReturnRecord r : returns) {
                String condition = r.getInspectionCondition();
                if (condition == null) {
                    condition = "-";                  
                }
                String refund = "-";
                String deduction = "-";
                if (r.isRefundPaid()) {
                    refund = String.format("%,.2f", r.getRefundAmount());
                    deduction = String.format("%,.2f", r.getDeduction());
                }
                writeLine(out, String.format("%-6d %-16.16s %-22.22s %-4d %-11s %-10s %-10s %-13s %s",
                        r.getReturnId(),
                        r.getCustomerName(),
                        r.getProductName(),
                        r.getQuantity(),
                        r.getRequestDate(),
                        r.getStatus(),
                        condition,
                        refund,
                        deduction));
            }

           
            writeTitle(out, "SECTION 3 - FRAUD ALERT LOG");
            if (alerts.isEmpty()) {
                writeLine(out, "No fraud alerts recorded.");
            } else {
                writeLine(out, String.format("%-8s %-16s %-6s %-26s %-11s %-10s %s",
                        "AlertID", "Customer", "RetID", "Rule", "Date", "Status", "Admin remarks"));
                writeLine(out, "-".repeat(100));

                for (FraudAlertRecord a : alerts) {
                    String remarks = a.getAdminRemarks();
                    if (remarks == null) {
                        remarks = "-";               
                    }
                    writeLine(out, String.format("%-8d %-16.16s %-6d %-26.26s %-11s %-10s %s",
                            a.getAlertId(),
                            a.getCustomerName(),
                            a.getReturnId(),
                            a.getRuleType(),
                            a.getAlertDate(),
                            a.getAlertStatus(),
                            remarks));
                }
            }

           
            writeLine(out, "");
            writeLine(out, "=".repeat(100));
            writeLine(out, "END OF REPORT");
            writeLine(out, "=".repeat(100));
        }

        return file;
    }

   
    private void writeTitle(BufferedWriter out, String title) throws IOException {
        writeLine(out, "");
        writeLine(out, "-".repeat(100));
        writeLine(out, title);
        writeLine(out, "-".repeat(100));
    }

    
    private void writeLine(BufferedWriter out, String text) throws IOException {
        out.write(text);
        out.newLine();
    }
}
