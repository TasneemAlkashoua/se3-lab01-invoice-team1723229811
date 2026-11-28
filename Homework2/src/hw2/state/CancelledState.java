package hw2.state;

import hw2.strategy.PaymentStrategy;

/** STATE pattern - concrete state: the order was cancelled (final state, nothing is allowed). */
public class CancelledState implements OrderState {

    private static final String REASON = "the order was cancelled and cannot be changed any more.";

    @Override
    public boolean pay(Order order) {
        return order.reject("pay", REASON);
    }

    @Override
    public boolean ship(Order order) {
        return order.reject("ship", REASON);
    }

    @Override
    public boolean deliver(Order order) {
        return order.reject("deliver", REASON);
    }

    @Override
    public boolean cancel(Order order) {
        return order.reject("cancel", "it is already cancelled.");
    }

    @Override
    public boolean choosePaymentMethod(Order order, PaymentStrategy strategy) {
        return order.reject("change the payment method of", REASON);
    }

    @Override
    public boolean isAwaitingPayment() {
        return false;
    }

    @Override
    public String getName() {
        return "CANCELLED";
    }
}
