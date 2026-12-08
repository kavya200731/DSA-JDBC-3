import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class ProductService {
    private final ProductDAO productDAO;
    private HashMap<Integer, Product> products = new HashMap<>();

    public ProductService(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    public void refresh() throws SQLException {
        products = productDAO.findAll();
    }

    public List<Product> getProducts() {
        return new ArrayList<>(products.values());
    }

    public Optional<Product> findById(int productId) {
        return Optional.ofNullable(products.get(productId));
    }

    public List<Product> lowStock(int threshold) {
        return products.values().stream()
                .filter(product -> product.getQuantity() < threshold)
                .toList();
    }

    public boolean updateQuantity(int productId, int quantity) throws SQLException {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        Product product = products.get(productId);
        if (product == null || !productDAO.updateQuantity(productId, quantity)) {
            return false;
        }
        product.setQuantity(quantity);
        return true;
    }
}
