import java.util.OptionalInt;
import java.util.Scanner;

public class EmployeePerformanceRanking {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        System.out.print("Number of performance scores: ");
        int size = input.nextInt();
        if (size < 0) {
            throw new IllegalArgumentException("The number of scores cannot be negative.");
        }

        int[] scores = new int[size];
        System.out.println("Enter " + size + " scores:");
        for (int i = 0; i < size; i++) {
            scores[i] = input.nextInt();
        }

        OptionalInt secondHighest = findSecondHighestDistinct(scores);
        if (secondHighest.isPresent()) {
            System.out.println("Second Highest Score: " + secondHighest.getAsInt());
        } else {
            System.out.println("A second distinct highest score does not exist.");
        }
    }

    private static OptionalInt findSecondHighestDistinct(int[] scores) {
        boolean hasHighest = false;
        boolean hasSecondHighest = false;
        int highest = 0;
        int secondHighest = 0;

        for (int score : scores) {
            if (!hasHighest || score > highest) {
                if (hasHighest) {
                    secondHighest = highest;
                    hasSecondHighest = true;
                }
                highest = score;
                hasHighest = true;
            } else if (score < highest && (!hasSecondHighest || score > secondHighest)) {
                secondHighest = score;
                hasSecondHighest = true;
            }
        }

        return hasSecondHighest ? OptionalInt.of(secondHighest) : OptionalInt.empty();
    }
}
