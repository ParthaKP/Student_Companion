package studentcompanion.threading;

import java.util.Random;

public class NumberGenerator implements Runnable {
    private final SharedNumber sharedNumber;

    public NumberGenerator(SharedNumber sharedNumber) {
        this.sharedNumber = sharedNumber;
    }

    @Override
    public void run() {
        Random random = new Random();
        try {
            for (int count = 1; count <= 10; count++) {
                int number = random.nextInt(100);
                System.out.println("Generated " + count + ": " + number);
                sharedNumber.setNumber(number);
                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            System.out.println("Number generation stopped.");
        } finally {
            try {
                sharedNumber.finish();
            } catch (InterruptedException e) {
                System.out.println("Math workers are stopping.");
            }
        }
    }
}
