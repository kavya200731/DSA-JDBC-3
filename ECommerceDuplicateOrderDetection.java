import java.util.ArrayList;
import java.util.HashSet;
import java.util.Scanner;

public class ECommerceDuplicateOrderDetection {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        System.out.print("Number of order IDs: ");
        int size = input.nextInt();
        if (size < 0) {
            throw new IllegalArgumentException("The number of order IDs cannot be negative.");
        }

        HashSet<Integer> seen = new HashSet<>();
        HashSet<Integer> duplicateSet = new HashSet<>();
        ArrayList<Integer> duplicatesInInputOrder = new ArrayList<>();

        System.out.println("Enter " + size + " order IDs:");
        for (int i = 0; i < size; i++) {
            int orderId = input.nextInt();
            if (!seen.add(orderId) && duplicateSet.add(orderId)) {
                duplicatesInInputOrder.add(orderId);
            }
        }

        if (duplicatesInInputOrder.isEmpty()) {
            System.out.println("No duplicate order IDs found.");
        } else {
            System.out.println("Duplicate order IDs: " + duplicatesInInputOrder);
        }
    }
}
