package bookstore;

import bookstore.model.*;
import bookstore.service.*;
import bookstore.dsa.*;

public class App {
    public static void main(String[] args) {
        Inventory inv = new Inventory();
        inv.add(new Book("978-0", "Algorithms", "Sedgewick", 45.0, 10));
        inv.add(new Book("978-1", "Clean Code", "Martin", 39.0, 5));
        inv.add(new Book("978-2", "Effective Java", "Bloch", 49.0, 8));

        OrderProcessor p = new OrderProcessor(inv);

        Order o1 = new Order("ORD1", "Huy Nguyen", "HCM");
        o1.items.add(new OrderItem(inv.get("978-1"), 1));
        o1.items.add(new OrderItem(inv.get("978-2"), 2));
        o1.items.add(new OrderItem(inv.get("978-0"), 1));
        p.enqueue(o1);

        System.out.println("Queue size before: " + p.queueSize());
        p.processNextOrderByTitle().ifPresent(or -> System.out.println("Processed: " + or.id + " -> " + or.status));
        System.out.println("Queue size after: " + p.queueSize());

        Stats sBin = new Stats();
        System.out.println("Binary search: " + p.findByIdBinary("ORD1", sBin).isPresent() + " | " + sBin);

        Stats sLin = new Stats();
        System.out.println("Linear  search: " + p.findByIdLinear("ORD1", sLin).isPresent() + " | " + sLin);
    }
}
