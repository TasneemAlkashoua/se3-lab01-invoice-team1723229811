package hw2.external;

import hw2.model.Money;

/**
 * Simulates a THIRD-PARTY PayPal library.
 *
 * IMPORTANT: this class represents code we do NOT own, so it must not be modified
 * (the assignment forbids it). Its interface is different from PaymentStrategy:
 *  - the method is called makeTransaction, not pay;
 *  - it also needs a currency;
 *  - it returns a numeric status code instead of true/false.
 * That mismatch is exactly the problem the ADAPTER pattern solves
 * (see hw2.adapter.PayPalAdapter).
 */
public class ExternalPayPalLib {

    public static final int STATUS_OK = 200;
    public static final int STATUS_INVALID_AMOUNT = 400;
    public static final int STATUS_LIMIT_EXCEEDED = 402;

    private final String merchantAccount;
    private int lastTransactionNumber = 9000;
    private String lastTransactionId = "-";

    public ExternalPayPalLib(String merchantAccount) {
        this.merchantAccount = merchantAccount;
    }

    /** Returns a status code: 200 = approved, 400 = invalid amount, 402 = limit exceeded. */
    public int makeTransaction(double value, String currency) {
        System.out.println("[PayPalLib] makeTransaction(value=" + Money.plain(value)
                + ", currency=" + currency + ") for merchant " + merchantAccount);
        if (value <= 0) {
            return STATUS_INVALID_AMOUNT;
        }
        if (value > 10000) {
            return STATUS_LIMIT_EXCEEDED;
        }
        lastTransactionNumber++;
        lastTransactionId = "PP-" + lastTransactionNumber;
        return STATUS_OK;
    }

    public String getLastTransactionId() {
        return lastTransactionId;
    }
}
