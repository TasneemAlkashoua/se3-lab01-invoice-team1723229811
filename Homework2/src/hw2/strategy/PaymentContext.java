package hw2.strategy;

/**
 * STRATEGY pattern - the context.
 *
 * It keeps the payment strategy that is currently selected and lets us replace it
 * at run time with setPaymentStrategy(...). It never asks "which method is it?":
 * it simply calls pay(...) on whatever strategy it holds.
 */
public class PaymentContext {

    private PaymentStrategy strategy;

    /** Replaces the current payment method (can be called as often as needed). */
    public void setPaymentStrategy(PaymentStrategy strategy) {
        this.strategy = strategy;
    }

    public boolean hasStrategy() {
        return strategy != null;
    }

    /** Pays using the selected strategy. Callers must check hasStrategy() first. */
    public boolean pay(double amount) {
        if (strategy == null) {
            throw new IllegalStateException("No payment strategy has been selected");
        }
        return strategy.pay(amount);
    }

    /** Human readable name of the selected method, used when showing the order. */
    public String describe() {
        return hasStrategy() ? strategy.toString() : "(not selected)";
    }
}
