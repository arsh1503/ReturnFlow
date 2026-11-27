package member3;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;


public class TrackingMenu {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        run(sc);
        sc.close();
    }

    public static void run(Scanner sc) {

        ReturnRecordDAO dao = new ReturnRecordDAO();
        ReturnTracker tracker = new ReturnTracker();

        while (true) {

            System.out.println("\n===== TRACKING, ANALYTICS & AUDIT =====");
            System.out.println("1. Track a Return (by Return ID)");
            System.out.println("2. Track Returns of a Customer (by Customer ID)");
            System.out.println("3. Admin Analytics Dashboard");
            System.out.println("4. Export Audit Report");
            System.out.println("5. Back");

            int choice = readNumber(sc, "Enter your choice: ");

            try {
                if (choice == 1) {
                    int returnId = readNumber(sc, "Enter Return ID: ");
                    ReturnRecord r = dao.findByReturnId(returnId);
                    tracker.showTimeline(r);

                } else if (choice == 2) {
                    trackCustomer(sc, dao, tracker);

                } else if (choice == 3) {
                    showDashboard(dao);

                } else if (choice == 4) {
                    exportReport(dao);

                } else if (choice == 5) {
                    return;                       

                } else {
                    System.out.println("Invalid choice. Try again.");
                }

            } catch (RecordNotFoundException e) {
                System.out.println("\n" + e.getMessage());    

            } catch (SQLException e) {
                System.out.println("\nDatabase error: " + e.getMessage());

            } catch (IOException e) {
                System.out.println("\nCould not write the report file: " + e.getMessage());
            }
        }
    }

    
    private static void trackCustomer(Scanner sc, ReturnRecordDAO dao, ReturnTracker tracker)
            throws SQLException, RecordNotFoundException {

        int customerId = readNumber(sc, "Enter Customer ID: ");
        List<ReturnRecord> records = dao.findByCustomerId(customerId);

        if (records.isEmpty()) {
            System.out.println("\nThis customer has not requested any returns.");
            return;
        }

        tracker.showCustomerSummary(records);

        int returnId = readNumber(sc, "Enter a Return ID for full progress (0 to skip): ");

        if (returnId != 0) {
            boolean found = false;

           
            for (ReturnRecord r : records) {
                if (r.getReturnId() == returnId) {
                    tracker.showTimeline(r);
                    found = true;
                }
            }
            if (!found) {
                System.out.println("Return ID " + returnId + " does not belong to this customer.");
            }
        }
    }

    
    private static void showDashboard(ReturnRecordDAO dao) throws SQLException {

        AnalyticsService service = new AnalyticsService();
        AnalyticsSummary summary = service.analyze(dao.findAll(), dao.findAllFraudAlerts());

        System.out.println();
        System.out.println("==================================================================");
        System.out.println("                  RETURNFLOW ADMIN ANALYTICS DASHBOARD");
        System.out.println("==================================================================");
        for (String line : summary.summaryLines()) {
            System.out.println(line);
        }
        System.out.println("==================================================================");
    }

   
    private static void exportReport(ReturnRecordDAO dao) throws SQLException, IOException {

        List<ReturnRecord> returns = dao.findAll();
        List<FraudAlertRecord> alerts = dao.findAllFraudAlerts();
        AnalyticsSummary summary = new AnalyticsService().analyze(returns, alerts);

        AuditReportExporter exporter = new AuditReportExporter();
        File file = exporter.export(returns, alerts, summary, AuditReportExporter.DEFAULT_FILE_NAME);

        System.out.println("\nAudit report generated successfully!");
        System.out.println("Saved at: " + file.getAbsolutePath());
    }

    
    private static int readNumber(Scanner sc, String message) {

        while (true) {
            System.out.print(message);
            String text = sc.nextLine().trim();

            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
