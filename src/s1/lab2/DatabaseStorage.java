package s1.lab2;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DatabaseStorage implements InvoiceStorage {
    private final List<String> rows = new ArrayList<>();

    @Override
    public void save(InvoiceData invoice, double total) {
        rows.add(invoice.getNumber() + ";" + invoice.getCustomerEmail()
                + ";" + String.format(Locale.US, "%.2f", total));
    }

    @Override
    public List<String> getRows() { return rows; }
}
