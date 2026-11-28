package hw2.state;

import hw2.strategy.PaymentStrategy;

/** STATE pattern - concrete state: the order is on its way to the customer. */
public class ShippedState implements OrderState {

    @Override
    public boolean pay(Order order) {
        return order.reject("pay", "it has already been paid and shipped.");
    }

    @Override
    public boolean ship(Order order) {
        return order.reject("ship", "it has already been shipped.");
    }

    @Override
    public boolean deliver(Order order) {
        order.setState(new DeliveredState());
        System.out.println("[ORDER] Order #" + order.getId() + " was delivered to " + order.getCustomerName() + ".");
        return true;
    }

    @Override
    public boolean cancel(Order order) {
        return order.reject("cancel", "it has already left the warehouse, cancellation is no longer possible.");
    }

    @Override
    public boolean choosePaymentMethod(Order order, PaymentStrategy strategy) {
        return order.reject("change the payment method of", "the payment has already been accepted.");
    }

    @Override
    public boolean isAwaitingPayment() {
        return false;
    }

    @Override
    public String getName() {
        return "SHIPPED";
    }
}
