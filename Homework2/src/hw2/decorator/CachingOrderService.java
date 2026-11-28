package hw2.decorator;

import hw2.state.Order;

import java.util.HashMap;
import java.util.Map;

/**
 * DECORATOR pattern - concrete decorator 2: adds CACHING to findOrder.
 *
 * The first lookup of an order goes to the wrapped service (a cache MISS); the result is
 * remembered, so the next lookups of the same order are answered from memory (a cache HIT)
 * without calling the wrapped service at all.
 * The cache stores the Order object itself, so it never shows an outdated state.
 */
public class CachingOrderService extends OrderServiceDecorator {

    private final Map<Integer, Order> cache = new HashMap<Integer, Order>();
    private int hits = 0;
    private int misses = 0;

    public CachingOrderService(OrderService wrapped) {
        super(wrapped);
    }

    @Override
    public Order findOrder(int orderId) {
        Order cached = cache.get(orderId);
        if (cached != null) {
            hits++;
            System.out.println("[CACHE] HIT  for order #" + orderId + " (hits=" + hits + ", misses=" + misses + ")");
            return cached;
        }
        misses++;
        System.out.println("[CACHE] MISS for order #" + orderId + " (hits=" + hits + ", misses=" + misses + ")");
        Order order = super.findOrder(orderId);
        if (order != null) {
            cache.put(orderId, order);
        }
        return order;
    }
}
