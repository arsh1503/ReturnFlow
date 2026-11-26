package member1;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n========== RETURNFLOW ==========");
            System.out.println("1. Submit Return Request");
            System.out.println("2. Admin Fraud Panel");
            System.out.println("3. Exit");
            System.out.println("================================");

            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:

                    submitReturn(sc);
                    break;

                case 2:

                    adminMenu(sc);
                    break;

                case 3:

                    System.out.println("Thank you for using ReturnFlow!");
                    sc.close();
                    return;

                default:

                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // Customer return request menu

    public static void submitReturn(Scanner sc) {

        System.out.println("\n===== SUBMIT RETURN REQUEST =====");

        System.out.print("Enter Order Item ID: ");
        int orderItemId = sc.nextInt();

        System.out.print("Enter Return Quantity: ");
        int quantity = sc.nextInt();

        sc.nextLine();

        System.out.print("Enter Return Reason: ");
        String reason = sc.nextLine();

        ReturnRequest request = new ReturnRequest(
                orderItemId,
                quantity,
                reason);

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

    // Admin fraud management menu

    public static void adminMenu(Scanner sc) {

        FraudAdmin admin = new FraudAdmin();

        while (true) {

            System.out.println("\n===== ADMIN FRAUD PANEL =====");
            System.out.println("1. View Pending Alerts");
            System.out.println("2. Review Fraud Alert");
            System.out.println("3. Back to Main Menu");

            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();

            switch (choice) {

                case 1:

                    admin.viewPendingAlerts();
                    break;

                case 2:

                    System.out.print("Enter Alert ID: ");
                    int alertId = sc.nextInt();

                    System.out.println("1. Approve Alert (False Positive)");
                    System.out.println("2. Reject Alert (Fraud Confirmed)");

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
                        break;
                    }

                    System.out.print("Enter Admin Remarks: ");
                    String remarks = sc.nextLine();

                    admin.reviewAlert(alertId, status, remarks);
                    break;

                case 3:

                    return;

                default:

                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
