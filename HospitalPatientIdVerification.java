import java.util.Scanner;

public class HospitalPatientIdVerification {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        System.out.print("Number of patient IDs: ");
        int size = input.nextInt();
        if (size < 0) {
            throw new IllegalArgumentException("The number of IDs cannot be negative.");
        }
        int[] patientIds = new int[size];

        System.out.println("Enter " + size + " unique patient IDs in ascending order:");
        for (int i = 0; i < size; i++) {
            patientIds[i] = input.nextInt();
        }

        System.out.print("Patient ID to search: ");
        int target = input.nextInt();
        int index = binarySearch(patientIds, target);
        if (index >= 0) {
            System.out.println("Patient ID exists at index " + index + ".");
        } else {
            System.out.println("Patient ID does not exist.");
        }
    }

    private static int binarySearch(int[] values, int target) {
        int left = 0;
        int right = values.length - 1;
        while (left <= right) {
            int middle = left + (right - left) / 2;
            if (values[middle] == target) {
                return middle;
            }
            if (values[middle] < target) {
                left = middle + 1;
            } else {
                right = middle - 1;
            }
        }
        return -1;
    }

}
