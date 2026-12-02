package engine.io;

public class ConsoleOutput implements OutputHandler {
    @Override
    public void displayMessage(String message) {
        System.out.println(message);
    }
}
