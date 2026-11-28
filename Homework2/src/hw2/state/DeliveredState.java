package hw2.state;

import hw2.strategy.PaymentStrategy;

/** STATE pattern - concrete state: the order reached the customer (final state, nothing is allowed). */
public class DeliveredState implements OrderState {

    @Override
    public boolean pay(Order order) {
        return order.reject("pay", "it has already been paid and delivered.");
    }

    @Override
    public boolean ship(Order order) {
        return order.reject("ship", "it has already been delivered.");
    }

    @Override
    public boolean deliver(Order order) {
        return order.reject("deliver", "it has already been delivered.");
    }

    @Override
    public boolean cancel(Order order) {
        return order.reject("cancel", "a delivered order cannot be cancelled.");
    }

    @Override
    public boolean choosePaymentMethod(Order order, PaymentStrategy strategy) {
        return order.reject("change the payment method of", "the order is already completed.");
    }

    @Override
    public boolean isAwaitingPayment() {
        return false;
    }

    @Override
    public String getName() {
        return "DELIVERED";
    }
}
