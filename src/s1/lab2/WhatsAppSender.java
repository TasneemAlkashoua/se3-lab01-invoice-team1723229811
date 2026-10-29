package s1.lab2;

public class WhatsAppSender implements InvoiceSender {
    @Override
    public String send(InvoiceData invoice, String invoiceText) {
        String message = "To: sendwhatsapp\n"
                + "Subject: Invoice " + invoice.getNumber() + "\n\n"
                + invoiceText;
        System.out.println("Sending sendwhatsapp...");
        return message;
    }
}
