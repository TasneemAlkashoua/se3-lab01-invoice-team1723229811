package hw2.facade;

import hw2.model.OrderItem;
import hw2.state.Order;

import java.util.LinkedHashMap;
import java.util.Map;

/** FACADE pattern - subsystem class 1: keeps the stock of every product (test data in memory). */
public class InventoryService {

    private final Map<String, Integer> stock = new LinkedHashMap<String, Integer>();

    public InventoryService(Map<String, Integer> initialStock) {
        stock.putAll(initialStock);
    }

    /** Checks that every line of the order is available. Does not change the stock. */
    public boolean checkAvailability(Order order) {
        boolean allAvailable = true;
        for (OrderItem item : order.getItems()) {
            String name = item.getProduct().getName();
            int available = stock.containsKey(name) ? stock.get(name) : 0;
            if (available < item.getQuantity()) {
                System.out.println("[INVENTORY] Not enough stock for '" + name + "': requested "
                        + item.getQuantity() + ", available " + available + ".");
                allAvailable = false;
            }
        }
        if (allAvailable) {
            System.out.println("[INVENTORY] All items of order #" + order.getId() + " are in stock.");
        }
        return allAvailable;
    }

    /** Takes the ordered quantities out of the stock (called once the payment succeeded). */
    public void reserve(Order order) {
        if (order.isInventoryReserved()) {
            return;
        }
        for (OrderItem item : order.getItems()) {
            String name = item.getProduct().getName();
            stock.put(name, stock.get(name) - item.getQuantity());
        }
        order.setInventoryReserved(true);
        System.out.println("[INVENTORY] Stock reserved for order #" + order.getId() + ".");
    }

    /** Puts the quantities back (called when a paid order is cancelled). */
    public void release(Order order) {
        if (!order.isInventoryReserved()) {
            return;
        }
        for (OrderItem item : order.getItems()) {
            String name = item.getProduct().getName();
            stock.put(name, stock.get(name) + item.getQuantity());
        }
        order.setInventoryReserved(false);
        System.out.println("[INVENTORY] Stock released for order #" + order.getId() + ".");
    }

    public int getStock(String productName) {
        return stock.containsKey(productName) ? stock.get(productName) : 0;
    }
}
