package hw2.adapter;

import hw2.external.ExternalPayPalLib;
import hw2.model.Money;
import hw2.strategy.PaymentStrategy;

/**
 * ADAPTER pattern.
 *
 * Implements the interface our code expects (PaymentStrategy) and, inside, calls the
 * incompatible external library (ExternalPayPalLib). It translates:
 *   pay(amount)  ->  makeTransaction(amount, currency)
 *   status code  ->  true / false
 * so the rest of the system uses PayPal exactly like any other payment method,
 * without knowing it goes through an adapter.
 */
public class PayPalAdapter implements PaymentStrategy {

    private final ExternalPayPalLib paypal;   // the adaptee (we cannot change it)
    private final String currency;

    public PayPalAdapter(ExternalPayPalLib paypal, String currency) {
        this.paypal = paypal;
        this.currency = currency;
    }

    @Override
    public boolean pay(double amount) {
        int status = paypal.makeTransaction(amount, currency);
        boolean approved = (status == ExternalPayPalLib.STATUS_OK);
        if (approved) {
            System.out.println("[PAYPAL] Approved. Transaction " + paypal.getLastTransactionId()
                    + " for " + Money.format(amount) + ".");
        } else {
            System.out.println("[PAYPAL] DECLINED (status code " + status + ") for "
                    + Money.format(amount) + ".");
        }
        return approved;
    }

    @Override
    public String toString() {
        return "PayPal";
    }
}
