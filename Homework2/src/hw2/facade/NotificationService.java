package hw2.facade;

/** FACADE pattern - subsystem class 3: tells the customer what happened (here: prints a message). */
public class NotificationService {

    public void send(String customerName, String message) {
        System.out.println("[NOTIFY] To " + customerName + ": " + message);
    }
}
