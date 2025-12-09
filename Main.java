import java.util.*;

// ==================================================================
// Billable Interface (Abstraction through Interface)
// ==================================================================
interface Billable {
    double calculateSubtotal();
}

// ==================================================================
// Product (Abstract Class for Abstraction & Polymorphism)
// ==================================================================
abstract class Product {
    protected String productId;
    protected String name;
    protected double price;
    protected int quantityAvailable;

    public Product(String productId, String name, double price, int quantityAvailable) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantityAvailable = Math.max(0, quantityAvailable);
    }

    public String getProductId() { return productId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantityAvailable() { return quantityAvailable; }

    public void setQuantityAvailable(int quantityAvailable) {
        this.quantityAvailable = Math.max(0, quantityAvailable);
    }

    public boolean decreaseQuantity(int amount) {
        if (amount > 0 && amount <= quantityAvailable) {
            quantityAvailable -= amount;
            return true;
        }
        return false;
    }

    public void increaseQuantity(int amount) {
        if (amount > 0) quantityAvailable += amount;
    }

    // abstract → forces child classes to override (Polymorphism)
    public abstract String displayDetails();
}

// ==================================================================
// PhysicalProduct (Concrete Subclass)
// ==================================================================
class PhysicalProduct extends Product {
    private double weight;

    public PhysicalProduct(String productId, String name, double price, int quantityAvailable, double weight) {
        super(productId, name, price, quantityAvailable);
        this.weight = weight;
    }

    public double getWeight() { return weight; }

    @Override
    public String displayDetails() {
        return String.format("ID: %s, Name: %s, Price: ₹%.2f, Stock: %d, Weight: %.2fkg",
                productId, name, price, quantityAvailable, weight);
    }
}

// ==================================================================
// DigitalProduct (Concrete Subclass)
// ==================================================================
class DigitalProduct extends Product {
    private String downloadLink;

    public DigitalProduct(String productId, String name, double price, int quantityAvailable, String downloadLink) {
        super(productId, name, price, quantityAvailable);
        this.downloadLink = downloadLink;
    }

    public String getDownloadLink() { return downloadLink; }

    @Override
    public String displayDetails() {
        return String.format("ID: %s, Name: %s, Price: ₹%.2f, Stock: %d, Link: %s",
                productId, name, price, quantityAvailable, downloadLink);
    }
}

// ==================================================================
// CartItem (Generic Class using T extends Product)
// ==================================================================
class CartItem<T extends Product> implements Billable {
    private T product;
    private int quantity;

    public CartItem(T product, int quantity) {
        this.product = product;
        this.quantity = Math.max(1, quantity);
    }

    public T getProduct() { return product; }
    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) {
        if (quantity >= 0) this.quantity = quantity;
    }

    @Override
    public double calculateSubtotal() {
        return product.getPrice() * quantity;
    }

    @Override
    public String toString() {
        return String.format("Item: %s, Quantity: %d, Price: ₹%.2f, Subtotal: ₹%.2f",
                product.getName(), quantity, product.getPrice(), calculateSubtotal());
    }
}

// ==================================================================
// ShoppingCart (Uses Collections: HashMap + ArrayList)
// ==================================================================
class ShoppingCart<T extends Product> {
    private Map<String, CartItem<T>> items = new HashMap<>();
    private List<T> catalog = new ArrayList<>();

    public void addProductToCatalog(T product) {
        catalog.add(product);
    }

    public void displayCatalog() {
        System.out.println("\n--- Available Products ---");
        for (T product : catalog) {
            System.out.println(product.displayDetails());
        }
    }

    public void addItem(String productId, int quantity) {
        for (T product : catalog) {
            if (product.getProductId().equals(productId)) {
                if (product.decreaseQuantity(quantity)) {
                    items.put(productId,
                            new CartItem<>(product, items.getOrDefault(productId, new CartItem<>(product, 0)).getQuantity() + quantity));
                    System.out.printf("Added %d x %s to cart.%n", quantity, product.getName());
                } else {
                    System.out.println("Error: Not enough stock.");
                }
                return;
            }
        }
        System.out.println("Error: Product not found.");
    }

    public void removeItem(String productId) {
        if (items.containsKey(productId)) {
            CartItem<T> item = items.remove(productId);
            item.getProduct().increaseQuantity(item.getQuantity());
            System.out.printf("Removed %s from cart.%n", item.getProduct().getName());
        } else {
            System.out.println("Error: Item not found in cart.");
        }
    }

    public void updateQuantity(String productId, int newQuantity) {
        if (!items.containsKey(productId)) {
            System.out.println("Error: Item not found in cart.");
            return;
        }
        CartItem<T> item = items.get(productId);
        int diff = newQuantity - item.getQuantity();

        if (diff > 0 && !item.getProduct().decreaseQuantity(diff)) {
            System.out.println("Error: Not enough stock to update quantity.");
            return;
        }
        if (diff < 0) item.getProduct().increaseQuantity(-diff);

        item.setQuantity(newQuantity);
        System.out.printf("Updated %s quantity to %d.%n", item.getProduct().getName(), newQuantity);
    }

    public void displayCart() {
        System.out.println("\n--- Your Shopping Cart ---");
        if (items.isEmpty()) {
            System.out.println("Cart is empty.");
        } else {
            for (CartItem<T> item : items.values()) {
                System.out.println(item);
            }
            System.out.printf("Grand Total: ₹%.2f%n", getTotal());
        }
    }

    public double getTotal() {
        return items.values().stream().mapToDouble(CartItem::calculateSubtotal).sum();
    }
}

// ==================================================================
// Main Application
// ==================================================================
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ShoppingCart<Product> cart = new ShoppingCart<>();

        // Sample products
        cart.addProductToCatalog(new PhysicalProduct("P1", "Laptop", 55000, 5, 2.5));
        cart.addProductToCatalog(new DigitalProduct("P2", "E-Book", 500, 100, "http://ebook.link"));
        cart.addProductToCatalog(new PhysicalProduct("P3", "Phone", 20000, 10, 0.3));

        while (true) {
            System.out.println("\n===== Online Shopping Menu =====");
            System.out.println("1. View Products");
            System.out.println("2. Add Item to Cart");
            System.out.println("3. View Cart");
            System.out.println("4. Update Quantity");
            System.out.println("5. Remove Item");
            System.out.println("6. Checkout");
            System.out.println("7. Exit");
            System.out.print("Enter choice: ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1":
                    cart.displayCatalog();
                    break;
                case "2":
                    cart.displayCatalog();
                    System.out.print("Enter Product ID: ");
                    String pid = sc.nextLine().trim().toUpperCase();
                    System.out.print("Enter Quantity: ");
                    int qty = Integer.parseInt(sc.nextLine());
                    cart.addItem(pid, qty);
                    break;
                case "3":
                    cart.displayCart();
                    break;
                case "4":
                    cart.displayCart();
                    System.out.print("Enter Product ID: ");
                    String upid = sc.nextLine().trim().toUpperCase();
                    System.out.print("Enter New Quantity: ");
                    int newQty = Integer.parseInt(sc.nextLine());
                    cart.updateQuantity(upid, newQty);
                    break;
                case "5":
                    cart.displayCart();
                    System.out.print("Enter Product ID to remove: ");
                    String rid = sc.nextLine().trim().toUpperCase();
                    cart.removeItem(rid);
                    break;
                case "6":
                    cart.displayCart();
                    System.out.println("Thank you for shopping! Checkout complete.");
                    return;
                case "7":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}