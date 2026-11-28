package hw2.app;

import hw2.state.Order;

/**
 * Runs every prepared scenario in one go, without any typing, so the output can be
 * read (or screenshotted) from top to bottom. Start it with:
 *
 *     java -cp bin hw2.app.Main --demo
 *
 * This class is only a driver for the demonstration: it contains no business rules.
 * Every scenario goes through exactly the same objects the menu uses
 * (the decorated OrderService, the order's STATE, the chosen STRATEGY and the FACADE),
 * and each scenario starts from a fresh shop so the stock and the order numbers
 * always begin at the same values.
 */
final class Demo {

    private static int scenarioNumber = 0;

    private Demo() {
        // no instances
    }

    static void runAll() {
        System.out.println("HOMEWORK 2 - DESIGN PATTERNS - PREPARED SCENARIOS");
        System.out.println("Order service layers: Logging -> Caching -> Basic (Decorator pattern)");

        cardScenario();
        cashOnDeliveryScenario();
        payPalScenario();
        forbiddenTransitionsScenario();
        switchPaymentScenario();
        cancelReleasesStockScenario();

        System.out.println();
        System.out.println("All scenarios finished.");
    }

    // ------------------------------------------------------------------ scenarios

    /** 1) The happy path with a bank card, from creation to delivery. */
    private static void cardScenario() {
        Main shop = title("Successful order paid by CREDIT CARD",
                "create -> choose card -> checkout -> ship -> deliver -> show status");

        Order order = shop.newOrder("Lina", "Mouse", 2, "Keyboard", 1);
        step("Choose the payment method (STRATEGY)");
        shop.choose(order, "Credit Card");
        step("Pay: one call to the FACADE (inventory -> payment -> shipping -> notification)");
        shop.checkout().placeOrder(order);
        step("Ship and deliver (allowed by the STATE)");
        order.ship();
        order.deliver();
        step("Show the status through the decorated service (DECORATOR: first lookup = cache MISS)");
        System.out.println(shop.orders().findOrder(order.getId()).describe());
        step("Ask for the very same order again: this time the cache answers (HIT), the store is not touched");
        System.out.println(shop.orders().findOrder(order.getId()).describe());
    }

    /** 2) The happy path with cash on delivery: nothing is charged now. */
    private static void cashOnDeliveryScenario() {
        Main shop = title("Successful order paid CASH ON DELIVERY",
                "the money is collected by the courier, so no charge happens now");

        Order order = shop.newOrder("Omar", "Monitor", 2, "Keyboard", 1);
        step("Choose the payment method (STRATEGY)");
        shop.choose(order, "Cash on Delivery");
        step("Pay through the FACADE");
        shop.checkout().placeOrder(order);
        step("Ship and deliver");
        order.ship();
        order.deliver();
        System.out.println(shop.orders().findOrder(order.getId()).describe());
    }

    /** 3) The happy path with PayPal, which is reached through the ADAPTER. */
    private static void payPalScenario() {
        Main shop = title("Successful order paid by PAYPAL (through the ADAPTER)",
                "watch the [PayPalLib] line: that is the external library being called");

        Order order = shop.newOrder("Sara", "Laptop", 1, "Mouse", 2);
        step("Choose the payment method (STRATEGY, implemented by the ADAPTER)");
        shop.choose(order, "PayPal");
        step("Pay through the FACADE");
        shop.checkout().placeOrder(order);
        step("Ship and deliver");
        order.ship();
        order.deliver();
        System.out.println(shop.orders().findOrder(order.getId()).describe());
    }

    /** 4) Every operation the current state must refuse. */
    private static void forbiddenTransitionsScenario() {
        Main shop = title("FORBIDDEN TRANSITIONS (the STATE pattern at work)",
                "each refused operation prints an error and the order keeps its state");

        Order order = shop.newOrder("Hadi", "Mouse", 1);

        step("While PENDING");
        order.ship();                       // refused: not paid yet
        order.deliver();                    // refused: not shipped yet
        shop.checkout().placeOrder(order);  // refused: no payment method chosen yet

        step("Pay it properly, then try the forbidden operations again");
        shop.choose(order, "Credit Card");
        shop.checkout().placeOrder(order);

        step("While PAID");
        shop.checkout().placeOrder(order);  // refused: already paid
        order.deliver();                    // refused: not shipped yet
        shop.choose(order, "PayPal");       // refused: payment already accepted

        step("While SHIPPED");
        order.ship();
        order.ship();                       // refused: already shipped
        shop.checkout().cancelOrder(order); // refused: it already left the warehouse

        step("While DELIVERED (final state: nothing is allowed)");
        order.deliver();
        order.pay();
        order.ship();
        order.deliver();
        shop.checkout().cancelOrder(order);
    }

    /** 5) The same order, three payment methods, three different results. */
    private static void switchPaymentScenario() {
        Main shop = title("CHANGING THE PAYMENT METHOD OF THE SAME ORDER",
                "same amount, three strategies, three different outcomes");

        Order order = shop.newOrder("Rama", "Laptop", 3);   // 3600.00

        step("Attempt 1: credit card (limit 3000.00) -> refused");
        shop.choose(order, "Credit Card");
        shop.checkout().placeOrder(order);

        step("Attempt 2: cash on delivery (limit 2000.00) -> refused");
        shop.choose(order, "Cash on Delivery");
        shop.checkout().placeOrder(order);

        step("Attempt 3: PayPal -> accepted");
        shop.choose(order, "PayPal");
        shop.checkout().placeOrder(order);
        System.out.println(shop.orders().findOrder(order.getId()).describe());

        step("A product that is out of stock is refused before any charge");
        Order webcam = shop.newOrder("Noor", "Webcam", 1);
        shop.choose(webcam, "Credit Card");
        shop.checkout().placeOrder(webcam);
    }

    /** 6) Cancelling a paid order puts its items back on the shelf. */
    private static void cancelReleasesStockScenario() {
        Main shop = title("CANCELLING A PAID ORDER RELEASES THE STOCK",
                "the last three monitors are taken, then given back, then sold again");

        step("Yazan buys the last 3 monitors");
        Order yazan = shop.newOrder("Yazan", "Monitor", 3);
        shop.choose(yazan, "Credit Card");
        shop.checkout().placeOrder(yazan);

        step("Dana wants one monitor: refused, the shelf is empty");
        Order dana = shop.newOrder("Dana", "Monitor", 1);
        shop.choose(dana, "Credit Card");
        shop.checkout().placeOrder(dana);

        step("Yazan cancels: his monitors go back to the stock");
        shop.checkout().cancelOrder(yazan);

        step("Dana tries again: now it works");
        shop.checkout().placeOrder(dana);
        System.out.println(shop.orders().findOrder(dana.getId()).describe());
    }

    // ------------------------------------------------------------------ printing helpers

    /** Prints the scenario header and returns a brand-new shop for it. */
    private static Main title(String name, String explanation) {
        scenarioNumber++;
        System.out.println();
        System.out.println("======================================================================");
        System.out.println(" SCENARIO " + scenarioNumber + ": " + name);
        System.out.println(" " + explanation);
        System.out.println("======================================================================");
        return new Main(false);
    }

    private static void step(String text) {
        System.out.println();
        System.out.println("---- " + text + " ----");
    }
}
