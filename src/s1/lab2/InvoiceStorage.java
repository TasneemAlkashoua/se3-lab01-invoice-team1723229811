package s1.lab2;

import java.util.List;

public interface InvoiceStorage {
    void save(InvoiceData invoice, double total);
    List<String> getRows();
}
