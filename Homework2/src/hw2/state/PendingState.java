package hw2.state;

import hw2.model.Money;
import hw2.strategy.PaymentContext;
import hw2.strategy.PaymentStrategy;

/** STATE pattern - concrete state: the order was created and is waiting for payment. */
public class PendingState implements OrderState {

    @Override
    public boolean pay(Order order) {
        PaymentContext payment = order.getPaymentContext();
        if (!payment.hasStrategy()) {
            return order.reject("pay", "no payment method has been chosen yet (use option 2 first).");
        }
        // The actual payment is done by the selected STRATEGY.
        boolean accepted = payment.pay(order.getTotal());
        if (!accepted) {
            System.out.println("[PAYMENT] Payment failed, so order #" + order.getId()
                    + " stays PENDING. Choose another payment method (option 2) and try again.");
            return false;
        }
        order.setState(new PaidState());
        return true;
    }

    @Override
    public boolean ship(Order order) {
        return order.reject("ship", "payment has not been received yet. Pay first.");
    }

    @Override
    public boolean deliver(Order order) {
        return order.reject("deliver", "the order has not been shipped yet.");
    }

    @Override
    public boolean cancel(Order order) {
        order.setState(new CancelledState());
        System.out.println("[ORDER] Order #" + order.getId() + " cancelled. No payment had been taken.");
        return true;
    }

    @Override
    public boolean choosePaymentMethod(Order order, PaymentStrategy strategy) {
        order.getPaymentContext().setPaymentStrategy(strategy);
        System.out.println("[ORDER] Payment method of order #" + order.getId() + " set to "
                + order.getPaymentContext().describe() + ". Amount to pay: "
                + Money.format(order.getTotal()) + ".");
        return true;
    }

    @Override
    public boolean isAwaitingPayment() {
        return true;
    }

    @Override
    public String getName() {
        return "PENDING";
    }
}
