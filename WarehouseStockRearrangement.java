import java.util.Arrays;
import java.util.Scanner;

public class WarehouseStockRearrangement {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        System.out.print("Number of product quantities: ");
        int size = input.nextInt();
        if (size < 0) {
            throw new IllegalArgumentException("The array size cannot be negative.");
        }

        int[] quantities = new int[size];
        System.out.println("Enter " + size + " quantities:");
        for (int i = 0; i < size; i++) {
            quantities[i] = input.nextInt();
        }

        moveZerosToEnd(quantities);
        System.out.println("Rearranged quantities: " + Arrays.toString(quantities));
    }

    private static void moveZerosToEnd(int[] values) {
        int nextNonZero = 0;
        for (int value : values) {
            if (value != 0) {
                values[nextNonZero++] = value;
            }
        }
        while (nextNonZero < values.length) {
            values[nextNonZero++] = 0;
        }
    }
}
