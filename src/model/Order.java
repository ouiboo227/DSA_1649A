package bookstore.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {
    public final String id;
    public String customerName;
    public String shippingAddress;
    public final List<OrderItem> items = new ArrayList<>();
    public OrderStatus status = OrderStatus.NEW;
    public final LocalDateTime createdAt = LocalDateTime.now();

    public Order(String id, String customerName, String shippingAddress) {
        this.id = id; this.customerName = customerName; this.shippingAddress = shippingAddress;
    }

    @Override
    public String toString() {
        return id + " | " + customerName + " | " + status + " | items=" + items.size();
    }
}
