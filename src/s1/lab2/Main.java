package s1.lab2;

import java.util.List;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        PriceCalculator calc = new PriceCalculator();
        InvoiceFormatter fmt = new InvoiceFormatter();
        InvoiceStorage database = new DatabaseStorage();
        InvoiceStorage files = new FileStorage();
        InvoiceSender email = new EmailSender();
        InvoiceSender whatsapp = new WhatsAppSender();

        InvoiceData inv1 = new InvoiceData("INV-1", "lina@uni.edu");
        inv1.addItem("Book", 100, 2);
        run(inv1, database, database, files, calc, fmt, email, whatsapp);

        InvoiceData inv2 = new InvoiceData("INV-2", "omar@uni.edu");
        inv2.addItem("Laptop", 1200, 1);
        run(inv2, files, database, files, calc, fmt, email, whatsapp);

        InvoiceData inv3 = new InvoiceData("INV-3", "sara@uni.edu");
        inv3.addItem("Item", 500, 2);
        run(inv3, database, database, files, calc, fmt, email, whatsapp);
    }

    private static void run(InvoiceData inv, InvoiceStorage chosen,
                            InvoiceStorage database, InvoiceStorage files,
                            PriceCalculator calc, InvoiceFormatter fmt,
                            InvoiceSender email, InvoiceSender whatsapp) {
        InvoiceService emailService = new InvoiceService(calc, fmt, chosen, email);
        InvoiceService whatsappService = new InvoiceService(calc, fmt, chosen, whatsapp);

        String type = (chosen == database) ? "DATABASE" : "FILES";
        System.out.println("===== " + inv.getNumber() + " | storage: " + type + " =====");

        System.out.println("[1] Print invoice");
        emailService.printInvoice(inv);

        System.out.println();
        System.out.println("[2] Save invoice");
        emailService.save(inv);
        printStore("DATABASE", database.getRows());
        printStore("FILES", files.getRows());

        System.out.println();
        System.out.println("[3] Send by email");
        emailService.send(inv);

        System.out.println();
        System.out.println("[4] Send by WhatsApp");
        whatsappService.send(inv);

        System.out.println();
        System.out.println("[5] Total");
        System.out.println(String.format(Locale.US, "  Total: %.2f", emailService.total(inv)));
        System.out.println();
    }

    private static void printStore(String name, List<String> rows) {
        System.out.println("  " + name + " (" + rows.size() + (rows.size() == 1 ? " row)" : " rows)"));
        for (String row : rows) {
            System.out.println("    " + row);
        }
    }
}
