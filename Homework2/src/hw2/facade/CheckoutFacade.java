package hw2.facade;

import hw2.model.Money;
import hw2.state.Order;

/**
 * FACADE pattern - the single, simple entry point to the whole checkout process.
 *
 * Checking out needs several subsystems working in the right order:
 *   inventory -> payment (the selected STRATEGY, through the order's STATE) -> shipping -> notification.
 * The client (Main) calls placeOrder(order) ONCE and knows nothing about those services.
 */
public class CheckoutFacade {

    private final InventoryService inventory;
    private final ShippingService shipping;
    private final NotificationService notification;

    public CheckoutFacade(InventoryService inventory, ShippingService shipping,
                          NotificationService notification) {
        this.inventory = inventory;
        this.shipping = shipping;
        this.notification = notification;
    }

    /** Runs the whole checkout. Returns true only if every step succeeded. */
    public boolean placeOrder(Order order) {
        System.out.println("[CHECKOUT] Placing order #" + order.getId() + "...");

        // An order that is not waiting for payment cannot be checked out. We do not even touch
        // the inventory: the order's current STATE refuses the payment and explains why.
        if (!order.isAwaitingPayment()) {
            order.pay();    // always refused here, prints the standard [ERROR] message
            System.out.println("[CHECKOUT] FAILED: order #" + order.getId() + " is " + order.getStatusName()
                    + ", it cannot be placed. Nothing was done.");
            return false;
        }

        System.out.println("[CHECKOUT] Step 1/4: inventory");
        if (!inventory.checkAvailability(order)) {
            System.out.println("[CHECKOUT] FAILED: the order cannot be placed (stock problem). Nothing was charged.");
            return false;
        }

        System.out.println("[CHECKOUT] Step 2/4: payment");
        // order.pay() asks the current STATE if paying is allowed, then the chosen STRATEGY
        // takes the money, and finally the state moves to PAID.
        if (!order.pay()) {
            System.out.println("[CHECKOUT] FAILED: payment was not completed. Nothing else was done.");
            return false;
        }
        inventory.reserve(order);

        System.out.println("[CHECKOUT] Step 3/4: shipping");
        shipping.scheduleShipment(order);

        System.out.println("[CHECKOUT] Step 4/4: notification");
        notification.send(order.getCustomerName(), "Your order #" + order.getId() + " ("
                + Money.format(order.getTotal()) + ") is confirmed. Tracking number: "
                + order.getTrackingNumber() + ".");

        System.out.println("[CHECKOUT] Order #" + order.getId() + " placed successfully. State: "
                + order.getStatusName() + ".");
        return true;
    }

    /** Cancels an order and takes care of the side effects (stock, notification). */
    public boolean cancelOrder(Order order) {
        System.out.println("[CHECKOUT] Cancelling order #" + order.getId() + "...");
        if (!order.cancel()) {
            return false;
        }
        inventory.release(order);
        notification.send(order.getCustomerName(), "Your order #" + order.getId() + " has been cancelled.");
        return true;
    }
}
