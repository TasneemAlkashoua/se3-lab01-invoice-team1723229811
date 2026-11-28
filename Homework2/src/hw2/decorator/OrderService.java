package hw2.decorator;

import hw2.model.OrderItem;
import hw2.state.Order;

import java.util.List;

/**
 * DECORATOR pattern - the component interface.
 * Both the real order service and every decorator implement it, so the client
 * (Main) can use any combination of them through the same type.
 */
public interface OrderService {

    /** Creates a new order and stores it. */
    Order createOrder(String customerName, List<OrderItem> items);

    /** Returns the order with this id, or null when it does not exist. */
    Order findOrder(int orderId);
}
