import java.util.ArrayList;
import java.util.List;

public class Product {
    private String productName;
    private long price;
    private boolean inStock;
    private List<String> tags;

    public Product() {
        this("Unknown", 0, false, new ArrayList<>());
    }

    public Product(String productName) {
        this(productName, 0, false, new ArrayList<>());
    }

    public Product(String productName, long price) {
        this(productName, price, false, new ArrayList<>());
    }

    public Product(String productName, long price, boolean inStock) {
        this(productName, price, inStock, new ArrayList<>());
    }

    public Product(String productName, long price, List<String> tags) {
        this(productName, price, false, tags);
    }

    public Product(String productName, long price, boolean inStock, List<String> tags) {
        this.productName = (productName == null || productName.isEmpty()) ? "Unknown" : productName;
        this.price = Math.max(0, price);
        this.inStock = inStock;
        this.tags = (tags == null) ? new ArrayList<>() : new ArrayList<>(tags);
    }

    public Product(Product other) {
        if (other == null) {
            this.productName = "Unknown";
            this.price = 0;
            this.inStock = false;
            this.tags = new ArrayList<>();
        } else {
            this.productName = other.productName;
            this.price = other.price;
            this.inStock = other.inStock;
            this.tags = new ArrayList<>(other.tags);
        }
    }

    public List<String> getTags() {
        return new ArrayList<>(tags);
    }

    public void setTags(List<String> tags) {
        this.tags = (tags == null) ? new ArrayList<>() : new ArrayList<>(tags);
    }

    public void addTag(String tag) {
        if (tag != null && !tag.isEmpty()) {
            tags.add(tag);
        }
    }

    @Override
    public String toString() {
        return "Product{" +
                "productName='" + productName + '\'' +
                ", price=" + price +
                ", inStock=" + inStock +
                ", tags=" + tags +
                '}';
    }
}