package s1.lab2;

public class EmailSender implements InvoiceSender {
    @Override
    public String send(InvoiceData invoice, String invoiceText) {
        String message = "To: " + invoice.getCustomerEmail() + "\n"
                + "Subject: Invoice " + invoice.getNumber() + "\n\n"
                + invoiceText;
        System.out.println("Sending email...");
        return message;
    }
}
