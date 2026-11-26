import java.io.File;
import java.util.List;
import java.util.Scanner;
import member1.*;
import member3.*;

public class MainApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        WarehouseManager wm = new WarehouseManager();
        int choice = 0;

        while (choice != 6) {
            System.out.println("\n========== RETURNFLOW SYSTEM ==========");
            System.out.println("1. Submit Return Request");
            System.out.println("2. Track Return Status");
            System.out.println("3. Warehouse Inspection & Restocking");
            System.out.println("4. Process Refunds & Replacements");
            System.out.println("5. Admin Panel (Fraud, Analytics & Audit)");
            System.out.println("6. Exit");
            System.out.println("=======================================");
            System.out.print("Enter your choice: ");

            if (sc.hasNextInt()) {
                choice = sc.nextInt();
                sc.nextLine();
            } else {
                System.out.println("Invalid input. Enter a number from 1 to 6.");
                sc.nextLine();
                continue;
            }

            switch (choice) {
                case 1:
                    submitReturn(sc);
                    break;
                case 2:
                    trackReturnMenu(sc);
                    break;
                case 3:
                    wm.inspectReturns(sc);
                    break;
                case 4:
                    wm.processRefundOrReplacement(sc);
                    break;
                case 5:
                    adminPanelMenu(sc);
                    break;
                case 6:
                    System.out.println("Exiting ReturnFlow. Goodbye!");
                    break;
                default:
                    System.out.println("Please choose a valid option (1-6).");
            }
        }
        sc.close();
    }

    private static void submitReturn(Scanner sc) {
        System.out.println("\n===== SUBMIT RETURN REQUEST =====");
        System.out.print("Enter Order Item ID: ");
        int orderItemId = sc.nextInt();

        System.out.print("Enter Return Quantity: ");
        int quantity = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Return Reason: ");
        String reason = sc.nextLine();

        ReturnRequest request = new ReturnRequest(orderItemId, quantity, reason);
        ReturnDatabaseHandler dao = new ReturnDatabaseHandler();
        boolean result = dao.addReturnRequest(request);

        if (result) {
            System.out.println("\nReturn submitted successfully!");
            System.out.println("Return ID: " + request.getReturnId());
            System.out.println("Status: " + request.getStatus());
        } else {
            System.out.println("\nReturn request could not be submitted.");
        }
    }

    private static void trackReturnMenu(Scanner sc) {
        ReturnRecordDAO dao = new ReturnRecordDAO();
        ReturnTracker tracker = new ReturnTracker();

        System.out.println("\n===== LIVE RETURN TRACKER =====");
        System.out.println("1. Track by Return ID");
        System.out.println("2. Track by Customer ID");
        System.out.print("Enter choice: ");
        int opt = sc.nextInt();
        sc.nextLine();

        try {
            if (opt == 1) {
                System.out.print("Enter Return ID: ");
                int returnId = sc.nextInt();
                sc.nextLine();
                tracker.showTimeline(dao.findByReturnId(returnId));
            } else if (opt == 2) {
                System.out.print("Enter Customer ID: ");
                int customerId = sc.nextInt();
                sc.nextLine();
                List<ReturnRecord> records = dao.findByCustomerId(customerId);
                if (records.isEmpty()) {
                    System.out.println("No returns found for this customer.");
                    return;
                }
                tracker.showCustomerSummary(records);
            } else {
                System.out.println("Invalid choice.");
            }
        } catch (RecordNotFoundException e) {
            System.out.println(e.getMessage());
        } catch (Exception e) {
            System.out.println("Tracking Error: " + e.getMessage());
        }
    }

    private static void adminPanelMenu(Scanner sc) {
        FraudAdmin fraudAdmin = new FraudAdmin();

        while (true) {
            System.out.println("\n========== ADMIN PANEL ==========");
            System.out.println("1. View Pending Fraud Alerts");
            System.out.println("2. Review Fraud Alert");
            System.out.println("3. Admin Analytics Dashboard");
            System.out.println("4. Export Audit Report");
            System.out.println("5. Back to Main Menu");
            System.out.println("=================================");
            System.out.print("Enter your choice: ");

            if (!sc.hasNextInt()) {
                System.out.println("Invalid input. Enter a number from 1 to 5.");
                sc.nextLine();
                continue;
            }
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    fraudAdmin.viewPendingAlerts();
                    break;
                case 2:
                    System.out.print("Enter Alert ID: ");
                    int alertId = sc.nextInt();

                    System.out.println("1. Approve Alert (Clear)   2. Reject Alert (Confirm Fraud)");
                    System.out.print("Enter decision: ");
                    int decision = sc.nextInt();
                    sc.nextLine();

                    String status;
                    if (decision == 1) {
                        status = "APPROVED";
                    } else if (decision == 2) {
                        status = "REJECTED";
                    } else {
                        System.out.println("Invalid decision.");
                        continue;
                    }

                    System.out.print("Enter Admin Remarks: ");
                    String remarks = sc.nextLine();
                    fraudAdmin.reviewAlert(alertId, status, remarks);
                    break;
                case 3:
                    showAnalyticsDashboard();
                    break;
                case 4:
                    exportAuditReport();
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void showAnalyticsDashboard() {
        try {
            ReturnRecordDAO dao = new ReturnRecordDAO();
            AnalyticsSummary summary = new AnalyticsService().analyze(dao.findAll(), dao.findAllFraudAlerts());

            System.out.println("\n==================================================================");
            System.out.println("                  RETURNFLOW ADMIN ANALYTICS DASHBOARD");
            System.out.println("==================================================================");
            summary.summaryLines().forEach(System.out::println);
            System.out.println("==================================================================");
        } catch (Exception e) {
            System.out.println("Dashboard Error: " + e.getMessage());
        }
    }

    private static void exportAuditReport() {
        try {
            ReturnRecordDAO dao = new ReturnRecordDAO();
            List<ReturnRecord> returns = dao.findAll();
            List<FraudAlertRecord> alerts = dao.findAllFraudAlerts();
            AnalyticsSummary summary = new AnalyticsService().analyze(returns, alerts);

            File file = new AuditReportExporter().export(returns, alerts, summary, AuditReportExporter.DEFAULT_FILE_NAME);
            System.out.println("\nAudit report generated successfully!");
            System.out.println("Saved at: " + file.getAbsolutePath());
        } catch (Exception e) {
            System.out.println("Export Error: " + e.getMessage());
        }
    }
}