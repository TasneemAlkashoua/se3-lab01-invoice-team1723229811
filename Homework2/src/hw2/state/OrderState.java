package hw2.state;

import hw2.strategy.PaymentStrategy;

/**
 * STATE pattern - the common interface of all order states.
 *
 * Every operation receives the order (the context) so that a state can move it to
 * the next state. Each method returns true when the operation was allowed and
 * performed, and false when it was refused (the state prints a clear error message
 * and the order stays in its current state).
 */
public interface OrderState {

    boolean pay(Order order);

    boolean ship(Order order);

    boolean deliver(Order order);

    boolean cancel(Order order);

    /** Changing the payment method is only meaningful while the order is unpaid. */
    boolean choosePaymentMethod(Order order, PaymentStrategy strategy);

    /** True only while the order is still waiting for its payment (PENDING). */
    boolean isAwaitingPayment();

    /** Name shown to the user, e.g. "PENDING". */
    String getName();
}
