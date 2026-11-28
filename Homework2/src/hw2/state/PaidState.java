package hw2.state;

import hw2.model.Money;
import hw2.strategy.PaymentStrategy;

/** STATE pattern - concrete state: the payment was accepted, the order waits to be shipped. */
public class PaidState implements OrderState {

    @Override
    public boolean pay(Order order) {
        return order.reject("pay", "it has already been paid.");
    }

    @Override
    public boolean ship(Order order) {
        order.setState(new ShippedState());
        String tracking = order.getTrackingNumber() == null ? "-" : order.getTrackingNumber();
        System.out.println("[ORDER] Order #" + order.getId() + " has left the warehouse. Tracking number: "
                + tracking + ".");
        return true;
    }

    @Override
    public boolean deliver(Order order) {
        return order.reject("deliver", "it has not been shipped yet.");
    }

    @Override
    public boolean cancel(Order order) {
        order.setState(new CancelledState());
        System.out.println("[ORDER] Order #" + order.getId() + " cancelled. The payment arrangement ("
                + order.getPaymentContext().describe() + ", " + Money.format(order.getTotal())
                + ") is reversed.");
        return true;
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
        return "PAID";
    }
}
