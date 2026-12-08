import java.math.BigDecimal;

public class Product {
    private final int productId;
    private final String productName;
    private final String category;
    private int quantity;
    private final BigDecimal price;

    public Product(int productId, String productName, String category, int quantity,
                   BigDecimal price) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return productId + " | " + productName + " | " + category + " | quantity: "
                + quantity + " | ₹" + price;
    }
}
