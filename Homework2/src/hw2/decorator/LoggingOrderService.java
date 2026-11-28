package hw2.decorator;

import hw2.model.Money;
import hw2.model.OrderItem;
import hw2.state.Order;

import java.util.List;

/**
 * DECORATOR pattern - concrete decorator 1: adds LOGGING around every call,
 * then lets the wrapped service do the real work.
 */
public class LoggingOrderService extends OrderServiceDecorator {

    public LoggingOrderService(OrderService wrapped) {
        super(wrapped);
    }

    @Override
    public Order createOrder(String customerName, List<OrderItem> items) {
        System.out.println("[LOG] createOrder(customer=" + customerName + ", lines=" + items.size() + ")");
        Order order = super.createOrder(customerName, items);
        System.out.println("[LOG] createOrder -> order #" + order.getId()
                + ", total " + Money.format(order.getTotal()));
        return order;
    }

    @Override
    public Order findOrder(int orderId) {
        System.out.println("[LOG] findOrder(id=" + orderId + ")");
        Order order = super.findOrder(orderId);
        System.out.println("[LOG] findOrder -> " + (order == null ? "not found" : "found order #" + order.getId()));
        return order;
    }
}
