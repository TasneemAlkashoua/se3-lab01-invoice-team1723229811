package s1.lab1;

import java.util.List;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        // Invoice 1: book (no discount) -> DATABASE
        Invoice inv1 = new Invoice("INV-1", "lina@uni.edu");
        inv1.addItem("Book", 100, 2);
        run(inv1, "INV-1", "DATABASE");

        Invoice inv2 = new Invoice("INV-2", "omar@uni.edu");
        inv2.addItem("Laptop", 1200, 1);
        run(inv2, "INV-2", "FILES");

        Invoice inv3 = new Invoice("INV-3", "sara@uni.edu");
        inv3.addItem("Item", 500, 2);
        run(inv3, "INV-3", "DATABASE");
    }

    private static void run(Invoice inv, String number, String type) {
        System.out.println("===== " + number + " | storage: " + type + " =====");

        System.out.println("[1] Print invoice");
        inv.printInvoice();

        System.out.println();
        System.out.println("[2] Save invoice");
        inv.saveToDatabase(type);
        printStore("DATABASE", Invoice.DATABASE);
        printStore("FILES", Invoice.FILES);

        System.out.println();
        System.out.println("[3] Send by email");
        inv.sendEmail();

        System.out.println();
        System.out.println("[4] Send by WhatsApp");
        inv.sendwhatsapp();

        System.out.println();
        System.out.println("[5] Total");
        System.out.println(String.format(Locale.US, "  Total: %.2f", inv.calculateTotal()));
        System.out.println();
    }

    private static void printStore(String name, List<String> rows) {
        System.out.println("  " + name + " (" + rows.size() + (rows.size() == 1 ? " row)" : " rows)"));
        for (String row : rows) {
            System.out.println("    " + row);
        }
    }
}
