package hw2.app;

import hw2.adapter.PayPalAdapter;
import hw2.decorator.BasicOrderService;
import hw2.decorator.CachingOrderService;
import hw2.decorator.LoggingOrderService;
import hw2.decorator.OrderService;
import hw2.external.ExternalPayPalLib;
import hw2.facade.CheckoutFacade;
import hw2.facade.InventoryService;
import hw2.facade.NotificationService;
import hw2.facade.ShippingService;
import hw2.model.Money;
import hw2.model.OrderItem;
import hw2.model.Product;
import hw2.state.Order;
import hw2.strategy.CardPayment;
import hw2.strategy.CashOnDelivery;
import hw2.strategy.PaymentStrategy;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Console program of the simple order management system.
 *
 * Main is only the CLIENT: it reads the user's choices and calls the patterns.
 *  - STATE      : order.ship(), order.deliver() ... (the order decides what is allowed)
 *  - STRATEGY   : the payment methods are registered in a map and chosen by the user;
 *                 there is no if/else or switch that picks the payment method.
 *  - ADAPTER    : PayPal is registered like any other payment method.
 *  - DECORATOR  : orderService = Logging( Caching( Basic ) ) -- the original class is untouched.
 *  - FACADE     : checkout.placeOrder(order) is called once; Main does not know the services behind it.
 *
 * Run with the argument --echo to make the program print each answer it reads
 * (useful when the input comes from a file, as in the sample runs under docs/).
 */
public class Main {

    private final Scanner in = new Scanner(System.in);
    private final boolean echoInput;

    // DECORATOR: the client only sees the OrderService interface.
    private final OrderService orderService =
            new LoggingOrderService(new CachingOrderService(new BasicOrderService()));

    // FACADE: the client only sees the facade, not the three services inside it.
    private final CheckoutFacade checkout;

    private final List<Product> catalog = new ArrayList<Product>();

    // STRATEGY: registry of payment methods. A new method = one new line here.
    private final Map<String, PaymentStrategy> paymentMethods = new LinkedHashMap<String, PaymentStrategy>();

    // The menu is a table "number -> action", so no switch / if-else chain is needed.
    private final Map<Integer, Runnable> actions = new LinkedHashMap<Integer, Runnable>();

    private Order current;      // the order the menu operations work on
    private boolean running = true;

    public Main(boolean echoInput) {
        this.echoInput = echoInput;

        catalog.add(new Product("Laptop", 1200.00));
        catalog.add(new Product("Monitor", 300.00));
        catalog.add(new Product("Keyboard", 45.00));
        catalog.add(new Product("Mouse", 25.00));
        catalog.add(new Product("Webcam", 80.00));      // out of stock on purpose

        Map<String, Integer> stock = new LinkedHashMap<String, Integer>();
        stock.put("Laptop", 5);
        stock.put("Monitor", 3);
        stock.put("Keyboard", 20);
        stock.put("Mouse", 50);
        stock.put("Webcam", 0);
        checkout = new CheckoutFacade(new InventoryService(stock), new ShippingService(),
                new NotificationService());

        paymentMethods.put("Credit Card", new CardPayment("Demo Customer", "**** **** **** 4242", 3000.00));
        paymentMethods.put("Cash on Delivery", new CashOnDelivery(2000.00));
        paymentMethods.put("PayPal", new PayPalAdapter(new ExternalPayPalLib("shop@example.com"), "USD"));

        actions.put(1, new Runnable() { public void run() { createOrder(); } });
        actions.put(2, new Runnable() { public void run() { choosePayment(); } });
        actions.put(3, new Runnable() { public void run() { pay(); } });
        actions.put(4, new Runnable() { public void run() { ship(); } });
        actions.put(5, new Runnable() { public void run() { deliver(); } });
        actions.put(6, new Runnable() { public void run() { cancel(); } });
        actions.put(7, new Runnable() { public void run() { showStatus(); } });
        actions.put(8, new Runnable() { public void run() { running = false; System.out.println("Goodbye!"); } });
    }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--demo")) {
            Demo.runAll();          // all prepared scenarios, no typing needed
            return;
        }
        boolean echo = args.length > 0 && args[0].equals("--echo");
        new Main(echo).run();
    }

    // ------------------------------------------------------------------ used by Demo

    /** Builds an order through the decorated service, like menu option 1 does. */
    Order newOrder(String customer, Object... productAndQuantity) {
        List<OrderItem> items = new ArrayList<OrderItem>();
        for (int i = 0; i < productAndQuantity.length; i += 2) {
            Product product = findProduct((String) productAndQuantity[i]);
            addOrMerge(items, product, ((Integer) productAndQuantity[i + 1]).intValue());
        }
        current = orderService.createOrder(customer, items);
        System.out.println("[ORDER] Order #" + current.getId() + " created for " + customer + ". Total: "
                + Money.format(current.getTotal()) + ".");
        return current;
    }

    /** Hands the order the strategy registered under this name, like menu option 2 does. */
    void choose(Order order, String methodName) {
        order.choosePaymentMethod(paymentMethods.get(methodName));
    }

    CheckoutFacade checkout() {
        return checkout;
    }

    OrderService orders() {
        return orderService;
    }

    private Product findProduct(String name) {
        for (Product p : catalog) {
            if (p.getName().equals(name)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Unknown product: " + name);
    }

    // ------------------------------------------------------------------ menu loop

    private void run() {
        System.out.println("Order service layers: Logging -> Caching -> Basic (Decorator pattern)");
        while (running) {
            printMenu();
            String line = readLine("Choice: ");
            if (line == null) {                       // input finished (end of file)
                System.out.println("[END OF INPUT] Exiting.");
                break;
            }
            Runnable action = actions.get(parseNumber(line));
            if (action == null) {
                System.out.println("[ERROR] Invalid choice. Please enter a number from 1 to 8.");
            } else {
                action.run();
            }
        }
    }

    private void printMenu() {
        String info = current == null
                ? "none yet (use option 1)"
                : "#" + current.getId() + " | State: " + current.getStatusName()
                  + " | Payment: " + current.getPaymentDescription();
        System.out.println();
        System.out.println("======================================================================");
        System.out.println(" ORDER MANAGEMENT SYSTEM");
        System.out.println(" Current order: " + info);
        System.out.println("======================================================================");
        System.out.println(String.format(" %-28s%s", "1) Create order", "5) Deliver order"));
        System.out.println(String.format(" %-28s%s", "2) Choose payment method", "6) Cancel order"));
        System.out.println(String.format(" %-28s%s", "3) Pay (checkout)", "7) Show status"));
        System.out.println(String.format(" %-28s%s", "4) Ship order", "8) Exit"));
    }

    // ------------------------------------------------------------------ menu actions

    /** 1) Create order. */
    private void createOrder() {
        String customer = readLine("Customer name: ");
        if (customer == null) {
            return;
        }
        if (customer.isEmpty()) {
            System.out.println("[ERROR] The customer name cannot be empty. Order not created.");
            return;
        }

        System.out.println("Catalog:");
        for (int i = 0; i < catalog.size(); i++) {
            Product p = catalog.get(i);
            System.out.println("  " + (i + 1) + ") " + p.getName() + " - " + Money.format(p.getPrice()));
        }

        List<OrderItem> items = new ArrayList<OrderItem>();
        while (true) {
            String answer = readLine("Product number (0 = finish): ");
            if (answer == null) {
                return;
            }
            int number = parseNumber(answer);
            if (number == 0) {
                break;
            }
            if (number < 1 || number > catalog.size()) {
                System.out.println("[ERROR] Unknown product number. Choose 1-" + catalog.size() + " or 0 to finish.");
                continue;
            }
            String qtyText = readLine("Quantity: ");
            if (qtyText == null) {
                return;
            }
            int quantity = parseNumber(qtyText);
            if (quantity < 1) {
                System.out.println("[ERROR] The quantity must be a whole number of at least 1.");
                continue;
            }
            Product product = catalog.get(number - 1);
            addOrMerge(items, product, quantity);
            System.out.println("  added " + quantity + " x " + product.getName());
        }

        if (items.isEmpty()) {
            System.out.println("[ERROR] An order needs at least one item. Order not created.");
            return;
        }
        current = orderService.createOrder(customer, items);
        System.out.println("[ORDER] Order #" + current.getId() + " created for " + customer + ". Total: "
                + Money.format(current.getTotal()) + ". It is now the current order.");
    }

    /** 2) Choose (or change) the payment method of an order. */
    private void choosePayment() {
        Order order = selectOrder(false);
        if (order == null) {
            return;
        }
        List<String> names = new ArrayList<String>(paymentMethods.keySet());
        System.out.println("Payment methods:");
        for (int i = 0; i < names.size(); i++) {
            System.out.println("  " + (i + 1) + ") " + names.get(i));
        }
        String answer = readLine("Method number: ");
        if (answer == null) {
            return;
        }
        int number = parseNumber(answer);
        if (number < 1 || number > names.size()) {
            System.out.println("[ERROR] Unknown payment method. Nothing changed.");
            return;
        }
        // STRATEGY: we hand the chosen strategy object to the order; no code looks at which one it is.
        order.choosePaymentMethod(paymentMethods.get(names.get(number - 1)));
    }

    /** 3) Pay = complete checkout through the FACADE (one single call). */
    private void pay() {
        Order order = selectOrder(false);
        if (order != null) {
            checkout.placeOrder(order);
        }
    }

    /** 4) Ship. */
    private void ship() {
        Order order = selectOrder(false);
        if (order != null) {
            order.ship();
        }
    }

    /** 5) Deliver. */
    private void deliver() {
        Order order = selectOrder(false);
        if (order != null) {
            order.deliver();
        }
    }

    /** 6) Cancel (through the facade so stock is released and the customer is notified). */
    private void cancel() {
        Order order = selectOrder(false);
        if (order != null) {
            checkout.cancelOrder(order);
        }
    }

    /** 7) Show status: the order is always looked up through the decorated service (log + cache). */
    private void showStatus() {
        Order order = selectOrder(true);
        if (order != null) {
            System.out.println(order.describe());
        }
    }

    // ------------------------------------------------------------------ helpers

    /**
     * Asks which order to work on. Pressing Enter means "the current order" (the last one created
     * or selected); typing a number selects that order. A typed number is looked up through the
     * decorated OrderService, so it is logged and cached. With alwaysLookUp the lookup is done
     * even for the current order (used by "Show status").
     * Returns null (after printing an error) when there is no such order.
     */
    private Order selectOrder(boolean alwaysLookUp) {
        String hint = current == null ? "" : " (Enter = current #" + current.getId() + ")";
        String answer = readLine("Order id" + hint + ": ");
        if (answer == null) {
            return null;
        }
        if (answer.isEmpty() && current == null) {
            System.out.println("[ERROR] There is no current order. Create one first (option 1).");
            return null;
        }
        if (answer.isEmpty() && !alwaysLookUp) {
            return current;
        }
        int id = answer.isEmpty() ? current.getId() : parseNumber(answer);
        Order found = orderService.findOrder(id);
        if (found == null) {
            System.out.println("[ERROR] Order '" + answer + "' does not exist.");
            return null;
        }
        current = found;
        return found;
    }

    /** If the product is already in the list its quantity grows, otherwise a new line is added. */
    private void addOrMerge(List<OrderItem> items, Product product, int quantity) {
        for (OrderItem item : items) {
            if (item.getProduct() == product) {
                item.addQuantity(quantity);
                return;
            }
        }
        items.add(new OrderItem(product, quantity));
    }

    /** Prints the prompt and returns the typed line (trimmed), or null when the input has ended. */
    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            System.out.println();
            return null;
        }
        String line = in.nextLine().trim();
        if (echoInput) {
            System.out.println(line);
        }
        return line;
    }

    /** Converts text to a number; anything that is not a whole number becomes -1 (invalid). */
    private int parseNumber(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
