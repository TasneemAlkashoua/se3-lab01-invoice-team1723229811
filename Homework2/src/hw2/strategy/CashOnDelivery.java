package hw2.strategy;

import hw2.model.Money;

/**
 * STRATEGY pattern - concrete strategy 2: pay cash when the order arrives.
 * Nothing is charged now: the courier collects the money on delivery.
 * Like real shops, we only accept cash on delivery up to a maximum amount.
 */
public class CashOnDelivery implements PaymentStrategy {

    private final double maxAmount;

    public CashOnDelivery(double maxAmount) {
        this.maxAmount = maxAmount;
    }

    @Override
    public boolean pay(double amount) {
        if (amount > maxAmount) {
            System.out.println("[COD] REJECTED: cash on delivery is limited to "
                    + Money.format(maxAmount) + " per order, this order is "
                    + Money.format(amount) + ".");
            return false;
        }
        System.out.println("[COD] Accepted. The courier will collect "
                + Money.format(amount) + " in cash when the order is delivered.");
        return true;
    }

    @Override
    public String toString() {
        return "Cash on Delivery";
    }
}
