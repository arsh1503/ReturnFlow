
package member1;

public class Main {

    public static void main(String[] args) {

        ReturnRequest request = new ReturnRequest(
            1,
            1,
            "Product is damaged"
        );

        ReturnDAO dao = new ReturnDAO();

        boolean result = dao.addReturnRequest(request);

        if (result) {

            System.out.println("\n===== RETURN REQUEST DETAILS =====");

            System.out.println("Return ID: " + request.getReturnId());
            System.out.println("Order Item ID: " + request.getOrderItemId());
            System.out.println("Quantity: " + request.getQuantityRequested());
            System.out.println("Reason: " + request.getReason());
            System.out.println("Status: " + request.getStatus());
        }
    }
}
