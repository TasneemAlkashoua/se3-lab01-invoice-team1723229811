package s1.lab2;

public class InvoiceService {
    private final PriceCalculator calculator;
    private final InvoiceFormatter formatter;
    private final InvoiceStorage storage;
    private final InvoiceSender sender;

    public InvoiceService(PriceCalculator calculator, InvoiceFormatter formatter,
                          InvoiceStorage storage, InvoiceSender sender) {
        this.calculator = calculator;
        this.formatter = formatter;
        this.storage = storage;
        this.sender = sender;
    }

    public String printInvoice(InvoiceData invoice) {
        String text = formatter.format(invoice, calculator.calculateTotal(invoice));
        System.out.println(text);
        return text;
    }

    public void save(InvoiceData invoice) {
        storage.save(invoice, calculator.calculateTotal(invoice));
    }

    public String send(InvoiceData invoice) {
        String text = printInvoice(invoice);
        return sender.send(invoice, text);
    }

    public double total(InvoiceData invoice) {
        return calculator.calculateTotal(invoice);
    }
}
