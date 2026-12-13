package studentcompanion.threading;

public class CubeCalculator implements Runnable {
    private final SharedNumber sharedNumber;

    public CubeCalculator(SharedNumber sharedNumber) {
        this.sharedNumber = sharedNumber;
    }

    @Override
    public void run() {
        try {
            int number;
            while ((number = sharedNumber.getOddNumber()) >= 0) {
                System.out.println("Cube of " + number + " = " + (number * number * number));
            }
        } catch (InterruptedException e) {
            System.out.println("Cube calculator stopped.");
        }
    }
}
