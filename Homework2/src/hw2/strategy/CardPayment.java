package hw2.strategy;

import hw2.model.Money;

/**
 * STRATEGY pattern - concrete strategy 1: pay by bank card.
 * Test data only (no real card numbers). The card refuses amounts above its limit.
 */
public class CardPayment implements PaymentStrategy {

    private final String cardHolder;
    private final String maskedNumber;
    private final double creditLimit;

    public CardPayment(String cardHolder, String maskedNumber, double creditLimit) {
        this.cardHolder = cardHolder;
        this.maskedNumber = maskedNumber;
        this.creditLimit = creditLimit;
    }

    @Override
    public boolean pay(double amount) {
        if (amount > creditLimit) {
            System.out.println("[CARD] DECLINED: " + Money.format(amount)
                    + " is above the credit limit (" + Money.format(creditLimit)
                    + ") of card " + maskedNumber + ".");
            return false;
        }
        System.out.println("[CARD] Charged " + Money.format(amount) + " to card "
                + maskedNumber + " (" + cardHolder + "). Payment approved.");
        return true;
    }

    @Override
    public String toString() {
        return "Credit Card (" + maskedNumber + ")";
    }
}
