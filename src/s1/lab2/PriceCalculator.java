package s1.lab2;

public class PriceCalculator {
    private static final double DISCOUNT_THRESHOLD = 1000;
    private static final double DISCOUNT_RATE = 0.05;
    private static final double TAX_RATE = 0.15;

    public double calculateTotal(InvoiceData invoice) {
        double sum = 0;
        for (InvoiceItem it : invoice.getItems()) {
            sum += it.subtotal();
        }
        if (sum > DISCOUNT_THRESHOLD) {
            sum = sum * (1 - DISCOUNT_RATE);
        }
        return sum * (1 + TAX_RATE);
    }
}
