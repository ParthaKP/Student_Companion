package studentcompanion.threading;

public class MathChallenge {
    public static void start() {
        SharedNumber sharedNumber = new SharedNumber();
        Thread generatorThread = new Thread(new NumberGenerator(sharedNumber));
        Thread squareThread = new Thread(new SquareCalculator(sharedNumber));
        Thread cubeThread = new Thread(new CubeCalculator(sharedNumber));

        // The generator is the program's main worker; calculator threads stop with it.
        squareThread.setDaemon(true);
        cubeThread.setDaemon(true);

        generatorThread.start();
        squareThread.start();
        cubeThread.start();
    }
}
