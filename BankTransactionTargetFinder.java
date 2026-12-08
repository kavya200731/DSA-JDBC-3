import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class BankTransactionTargetFinder {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        System.out.print("Number of transactions: ");
        int size = input.nextInt();
        if (size < 0) {
            throw new IllegalArgumentException("The number of transactions cannot be negative.");
        }

        int[] amounts = new int[size];
        System.out.println("Enter " + size + " transaction amounts:");
        for (int i = 0; i < size; i++) {
            amounts[i] = input.nextInt();
        }
        System.out.print("Target amount: ");
        int target = input.nextInt();

        int[] pair = findPair(amounts, target);
        if (pair == null) {
            System.out.println("No matching transactions");
        } else {
            System.out.printf("Matching transaction values: %d and %d%n",
                    amounts[pair[0]], amounts[pair[1]]);
            System.out.printf("Indices: %d and %d%n", pair[0], pair[1]);
        }
    }

    private static int[] findPair(int[] amounts, int target) {
        Map<Integer, Integer> firstIndexByAmount = new HashMap<>();
        for (int i = 0; i < amounts.length; i++) {
            long complement = (long) target - amounts[i];
            if (complement >= Integer.MIN_VALUE && complement <= Integer.MAX_VALUE) {
                Integer previousIndex = firstIndexByAmount.get((int) complement);
                if (previousIndex != null) {
                    return new int[]{previousIndex, i};
                }
            }
            firstIndexByAmount.putIfAbsent(amounts[i], i);
        }
        return null;
    }
}
