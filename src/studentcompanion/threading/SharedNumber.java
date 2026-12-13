package studentcompanion.threading;

public class SharedNumber {
    private int number;
    private boolean numberAvailable = false;
    private boolean finished = false;

    // The generator waits until the previous value has been used.
    public synchronized void setNumber(int value) throws InterruptedException {
        while (numberAvailable) {
            wait();
        }
        number = value;
        numberAvailable = true;
        notifyAll();
    }

    // The square worker waits until an even number is available.
    public synchronized int getEvenNumber() throws InterruptedException {
        while (!finished && (!numberAvailable || number % 2 != 0)) {
            wait();
        }
        if (finished && (!numberAvailable || number % 2 != 0)) {
            return -1;
        }
        numberAvailable = false;
        notifyAll();
        return number;
    }

    // The cube worker waits until an odd number is available.
    public synchronized int getOddNumber() throws InterruptedException {
        while (!finished && (!numberAvailable || number % 2 == 0)) {
            wait();
        }
        if (finished && (!numberAvailable || number % 2 == 0)) {
            return -1;
        }
        numberAvailable = false;
        notifyAll();
        return number;
    }

    // Called after generation stops; wake workers so they can finish their loops.
    public synchronized void finish() throws InterruptedException {
        while (numberAvailable) {
            wait();
        }
        finished = true;
        notifyAll();
    }
}
