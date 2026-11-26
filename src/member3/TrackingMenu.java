package member3;

import java.io.File;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Menu for Member 3: Live Tracking, Business Analytics & Audit Export.
 *
 * To plug it into the main application, call from the main menu:
 *     member3.TrackingMenu.run(sc);
 * It can also be started on its own (see main below).
 */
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
            System.out.println("4. Export Audit Report (" + AuditReportExporter.DEFAULT_FILE_NAME + ")");
            System.out.println("5. Back");

            int choice = readInt(sc, "Enter your choice: ");

            try {
                switch (choice) {

                    case 1:
                        int returnId = readInt(sc, "Enter Return ID: ");
                        tracker.showTimeline(dao.findByReturnId(returnId));
                        break;

                    case 2:
                        trackCustomer(sc, dao, tracker);
                        break;

                    case 3:
                        showDashboard(dao);
                        break;

                    case 4:
                        exportReport(dao);
                        break;

                    case 5:
                        return;

                    default:
                        System.out.println("Invalid choice. Try again.");
                }

            } catch (RecordNotFoundException e) {
                System.out.println("\n" + e.getMessage());

            } catch (SQLException e) {
                System.out.println("\nDatabase error: " + e.getMessage());

            } catch (java.io.IOException e) {
                System.out.println("\nCould not write the report file: " + e.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------

    private static void trackCustomer(Scanner sc, ReturnRecordDAO dao, ReturnTracker tracker)
            throws SQLException, RecordNotFoundException {

        int customerId = readInt(sc, "Enter Customer ID: ");

        List<ReturnRecord> records = dao.findByCustomerId(customerId);

        if (records.isEmpty()) {
            System.out.println("\nThis customer has not requested any returns.");
            return;
        }

        tracker.showCustomerSummary(records);

        int returnId = readInt(sc, "Enter a Return ID for full progress (0 to skip): ");

        if (returnId != 0) {
            // look inside the list we already loaded - only this customer's returns are allowed
            records.stream()
                    .filter(r -> r.getReturnId() == returnId)
                    .findFirst()
                    .ifPresentOrElse(tracker::showTimeline,
                            () -> System.out.println("Return ID " + returnId
                                    + " does not belong to this customer."));
        }
    }

    private static void showDashboard(ReturnRecordDAO dao) throws SQLException {

        AnalyticsSummary summary = new AnalyticsService()
                .analyze(dao.findAll(), dao.findAllFraudAlerts());

        System.out.println();
        System.out.println("==================================================================");
        System.out.println("                  RETURNFLOW ADMIN ANALYTICS DASHBOARD");
        System.out.println("==================================================================");
        summary.summaryLines().forEach(System.out::println);
        System.out.println("==================================================================");
    }

    private static void exportReport(ReturnRecordDAO dao) throws SQLException, java.io.IOException {

        List<ReturnRecord> returns = dao.findAll();
        List<FraudAlertRecord> alerts = dao.findAllFraudAlerts();
        AnalyticsSummary summary = new AnalyticsService().analyze(returns, alerts);

        File file = new AuditReportExporter()
                .export(returns, alerts, summary, AuditReportExporter.DEFAULT_FILE_NAME);

        System.out.println("\nAudit report generated successfully!");
        System.out.println("Location: " + file.getAbsolutePath());
    }

    /** Reads a whole line and converts it to int, asking again on bad input (no crash). */
    private static int readInt(Scanner sc, String prompt) {

        while (true) {
            System.out.print(prompt);
            String text = sc.nextLine().trim();

            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
