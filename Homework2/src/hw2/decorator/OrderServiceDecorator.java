package hw2.decorator;

import hw2.model.OrderItem;
import hw2.state.Order;

import java.util.List;

/**
 * DECORATOR pattern - the abstract decorator.
 *
 * It IS an OrderService (so it can be used anywhere one is expected) and it HAS an
 * OrderService (the wrapped object). By default every call is simply forwarded to the
 * wrapped object; concrete decorators override only the calls they want to enrich.
 */
public abstract class OrderServiceDecorator implements OrderService {

    protected final OrderService wrapped;

    protected OrderServiceDecorator(OrderService wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public Order createOrder(String customerName, List<OrderItem> items) {
        return wrapped.createOrder(customerName, items);
    }

    @Override
    public Order findOrder(int orderId) {
        return wrapped.findOrder(orderId);
    }
}
