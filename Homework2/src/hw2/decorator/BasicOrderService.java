package hw2.decorator;

import hw2.model.OrderItem;
import hw2.state.Order;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DECORATOR pattern - the concrete component (the ORIGINAL order service).
 *
 * It only creates and stores orders. It knows nothing about logging or caching,
 * and it is never modified to get those features: they are added by wrapping it
 * with LoggingOrderService and CachingOrderService.
 */
public class BasicOrderService implements OrderService {

    private final Map<Integer, Order> store = new HashMap<Integer, Order>();
    private int nextId = 1;

    @Override
    public Order createOrder(String customerName, List<OrderItem> items) {
        Order order = new Order(nextId++, customerName, items);
        store.put(order.getId(), order);
        return order;
    }

    @Override
    public Order findOrder(int orderId) {
        // Simulates a slow lookup (for example a database query).
        System.out.println("[STORE] Loading order #" + orderId + " from the order store...");
        return store.get(orderId);
    }
}
