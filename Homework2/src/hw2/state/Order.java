package hw2.state;

import hw2.model.Money;
import hw2.model.OrderItem;
import hw2.strategy.PaymentContext;
import hw2.strategy.PaymentStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * STATE pattern - the context.
 *
 * The order never decides by itself what an operation means: it keeps the current
 * state object and DELEGATES pay / ship / deliver / cancel to it.
 * The order also owns a PaymentContext (STRATEGY pattern) holding the chosen payment method.
 */
public class Order {

    private final int id;
    private final String customerName;
    private final List<OrderItem> items;
    private final PaymentContext paymentContext = new PaymentContext();

    private OrderState state = new PendingState();   // every order starts as PENDING
    private String trackingNumber;
    private boolean inventoryReserved;

    public Order(int id, String customerName, List<OrderItem> items) {
        this.id = id;
        this.customerName = customerName;
        this.items = Collections.unmodifiableList(new ArrayList<OrderItem>(items));
    }

    // ---- operations delegated to the current state -------------------------

    public boolean pay() {
        return state.pay(this);
    }

    public boolean ship() {
        return state.ship(this);
    }

    public boolean deliver() {
        return state.deliver(this);
    }

    public boolean cancel() {
        return state.cancel(this);
    }

    public boolean choosePaymentMethod(PaymentStrategy strategy) {
        return state.choosePaymentMethod(this, strategy);
    }

    /** True while the order can still be paid (it is PENDING). */
    public boolean isAwaitingPayment() {
        return state.isAwaitingPayment();
    }

    // ---- used by the state classes (same package) -------------------------

    /** Moves the order to a new state and logs the transition. */
    void setState(OrderState newState) {
        System.out.println("[STATE] Order #" + id + ": " + state.getName() + " -> " + newState.getName());
        this.state = newState;
    }

    /** Prints the standard error message for a forbidden operation and returns false. */
    boolean reject(String operation, String reason) {
        System.out.println("[ERROR] Cannot " + operation + " order #" + id
                + " while it is " + state.getName() + ": " + reason);
        return false;
    }

    PaymentContext getPaymentContext() {
        return paymentContext;
    }

    // ---- information ------------------------------------------------------

    public int getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public double getTotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    public String getStatusName() {
        return state.getName();
    }

    public String getPaymentDescription() {
        return paymentContext.describe();
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public boolean isInventoryReserved() {
        return inventoryReserved;
    }

    public void setInventoryReserved(boolean inventoryReserved) {
        this.inventoryReserved = inventoryReserved;
    }

    /** Multi-line text describing the order (used by "Show status"). */
    public String describe() {
        StringBuilder sb = new StringBuilder();
        sb.append("--- Order #").append(id).append(" ---\n");
        sb.append("Customer : ").append(customerName).append('\n');
        for (OrderItem item : items) {
            sb.append("Item     : ").append(item.getQuantity()).append(" x ")
              .append(item.getProduct().getName()).append(" @ ")
              .append(Money.format(item.getProduct().getPrice())).append(" = ")
              .append(Money.format(item.getSubtotal())).append('\n');
        }
        sb.append("Total    : ").append(Money.format(getTotal())).append('\n');
        sb.append("State    : ").append(state.getName()).append('\n');
        sb.append("Payment  : ").append(paymentContext.describe()).append('\n');
        sb.append("Tracking : ").append(trackingNumber == null ? "-" : trackingNumber);
        return sb.toString();
    }
}
