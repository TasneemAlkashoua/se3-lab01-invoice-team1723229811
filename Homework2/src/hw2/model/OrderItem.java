package hw2.model;

/** One line of an order: a product and how many pieces of it were ordered. */
public class OrderItem {

    private final Product product;
    private int quantity;

    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    /** Used when the same product is added twice to the order being built. */
    public void addQuantity(int extra) {
        this.quantity += extra;
    }

    public double getSubtotal() {
        return product.getPrice() * quantity;
    }
}
