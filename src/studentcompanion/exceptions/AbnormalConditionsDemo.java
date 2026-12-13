package studentcompanion.exceptions;

public class AbnormalConditionsDemo {
    public static void run() {
        // Built-in exception, like the manual's parseInt("abc") example.
        try {
            Integer.parseInt("abc");
        } catch (NumberFormatException e) {
            System.out.println("Caught NumberFormatException: enter numbers in the application menus.");
        }

        // This manual example actually recurses until the JVM reports a full stack.
        try {
            generateStackOverflowError();
        } catch (StackOverflowError e) {
            System.out.println("Caught StackOverflowError demonstration.");
        }

        // Simulate an exhausted heap safely; allocating until the real heap is full
        // could terminate the whole student application.
        try {
            throw new OutOfMemoryError("Safe lab demonstration");
        } catch (OutOfMemoryError e) {
            System.out.println("Caught OutOfMemoryError demonstration.");
        }

        try {
            checkAge(15);
        } catch (InvalidAgeException e) {
            System.out.println("Caught InvalidAgeException: " + e.getMessage());
        }
    }

    private static void checkAge(int age) throws InvalidAgeException {
        if (age < 18) {
            throw new InvalidAgeException("Age must be 18 or above to vote.");
        }
        System.out.println("Eligible to vote.");
    }

    private static void generateStackOverflowError() {
        generateStackOverflowError();
    }
}
