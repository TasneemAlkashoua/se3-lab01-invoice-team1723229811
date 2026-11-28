package hw2.strategy;

/**
 * STRATEGY pattern - the common interface of every payment method.
 *
 * Each payment method (card, cash on delivery, PayPal...) is one interchangeable
 * algorithm behind this single method. The code that pays an order only knows
 * this interface, so a new payment method can be added without touching it.
 */
public interface PaymentStrategy {

    /**
     * Tries to pay the given amount.
     *
     * @return true if the payment was accepted, false if it was refused
     *         (the implementation prints the reason).
     */
    boolean pay(double amount);
}
