package member3;

import java.util.List;

public class ReturnTracker {

   
    public void showTimeline(ReturnRecord r) {

        int doneStages = 0;    

        System.out.println();
        System.out.println("=".repeat(66));
        System.out.println(" RETURN TRACKER  -  Return ID " + r.getReturnId());
        System.out.println("=".repeat(66));
        System.out.println(" Customer : " + r.getCustomerName() + " (ID " + r.getCustomerId() + ")");
        System.out.println(" Product  : " + r.getProductName() + "  x " + r.getQuantity()
                + "   [" + money(r.getGrossValue()) + "]");
        System.out.println(" Status   : " + r.getStatus());
        System.out.println("-".repeat(66));

      
        printStage("DONE", "1. Request submitted",
                r.getRequestDate() + " | Reason: " + r.getReason());
        doneStages++;

        
        if (r.isRejected() && !r.isInspected()) {
            String why = "Rejected";
            if (r.getRejectionReason() != null) {
                why = "Rejected - " + r.getRejectionReason();
            }
            printStage("STOP", "2. Review", why);
        } else if (r.getPendingAlertCount() > 0) {
            printStage("WAIT", "2. Review", "Held for fraud review");
        } else {
            printStage("DONE", "2. Review", "Accepted");
            doneStages++;
        }

     
        if (r.isInspected()) {
            printStage("DONE", "3. Product inspection", "Condition: " + r.getInspectionCondition());
            doneStages++;
        } else if (r.isRejected()) {
            printStage("SKIP", "3. Product inspection", "Not needed");
        } else {
            printStage("WAIT", "3. Product inspection", "Waiting for inspection");
        }

      
        if (r.hasRefund()) {
            String detail = money(r.getRefundAmount()) + " | " + r.getProcessedDate();
            if (r.isRefundPaid()) {
                printStage("DONE", "4. Refund", detail);
                doneStages++;
            } else {
                printStage("WAIT", "4. Refund", detail);
            }
            if (r.getDeduction() > 0) {
                System.out.println("                          Deduction applied: " + money(r.getDeduction()));
            }
        } else if (r.hasReplacement()) {
            if (r.isReplacementDone()) {
                printStage("DONE", "4. Replacement", "Replacement given | " + r.getProcessedDate());
                doneStages++;
            } else {
                printStage("WAIT", "4. Replacement", "In progress");
            }
        } else if (r.isRejected()) {
            printStage("SKIP", "4. Refund / replacement", "Not applicable");
        } else {
            printStage("WAIT", "4. Refund / replacement", "Waiting for decision");
        }

       
        if (r.isRejected()) {
            printStage("STOP", "5. Case closed", "Closed - request rejected");
        } else if (r.isRefundPaid() || r.isReplacementDone()) {
            printStage("DONE", "5. Case closed", "Completed");
            doneStages++;
        } else {
            printStage("WAIT", "5. Case closed", "Still open");
        }

    
        System.out.println("-".repeat(66));
        if (r.isRejected()) {
            System.out.println(" Progress : [##########] CLOSED - REJECTED");
        } else {
            int percent = doneStages * 100 / 5;         // 3 done stages = 60 %
            int hashes = percent / 10;                  // 60 % = 6 hashes
            System.out.println(" Progress : [" + "#".repeat(hashes) + "-".repeat(10 - hashes)
                    + "] " + percent + "% complete");
        }
        System.out.println("=".repeat(66));
    }

   
    public void showCustomerSummary(List<ReturnRecord> records) {

        ReturnRecord first = records.get(0);

        System.out.println();
        System.out.println("=".repeat(78));
        System.out.println(" RETURNS FOR " + first.getCustomerName() + " (Customer ID " + first.getCustomerId() + ")");
        System.out.println("=".repeat(78));
        System.out.printf(" %-6s %-22s %-4s %-12s %-12s %s%n",
                "RetID", "Product", "Qty", "Requested", "Status", "Stage");
        System.out.println("-".repeat(78));

        for (ReturnRecord r : records) {
            System.out.printf(" %-6d %-22.22s %-4d %-12s %-12s %s%n",
                    r.getReturnId(), r.getProductName(), r.getQuantity(),
                    r.getRequestDate(), r.getStatus(), currentStage(r));
        }
        System.out.println("=".repeat(78));
    }

   
    private String currentStage(ReturnRecord r) {

        if (r.isRejected()) {
            return "Closed (rejected)";
        }
        if (r.isRefundPaid() || r.isReplacementDone()) {
            return "Completed";
        }
        if (r.getPendingAlertCount() > 0) {
            return "Fraud review";
        }
        if (r.isInspected()) {
            return "Inspected";
        }
        return "Awaiting inspection";
    }

    private void printStage(String state, String name, String detail) {
    System.out.println(" [" + state + "] " + name + " : " + detail);
}
    // 55000 becomes "Rs. 55,000.00"
    private String money(double amount) {
        return String.format("Rs. %,.2f", amount);
    }
}
