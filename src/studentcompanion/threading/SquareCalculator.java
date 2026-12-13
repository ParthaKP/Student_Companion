package studentcompanion.threading;

public class SquareCalculator implements Runnable {
    private final SharedNumber sharedNumber;

    public SquareCalculator(SharedNumber sharedNumber) {
        this.sharedNumber = sharedNumber;
    }

    @Override
    public void run() {
        try {
            int number;
            while ((number = sharedNumber.getEvenNumber()) >= 0) {
                System.out.println("Square of " + number + " = " + (number * number));
            }
        } catch (InterruptedException e) {
            System.out.println("Square calculator stopped.");
        }
    }
}
