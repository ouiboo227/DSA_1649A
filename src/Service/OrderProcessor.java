package bookstore.service;

import bookstore.dsa.*;
import bookstore.model.*;

import java.util.*;
import java.util.stream.Collectors;

public class OrderProcessor {
    private final Inventory inventory;
    private final LinkedQueue<Order> orderQueue = new LinkedQueue<>();        // singly linked list queue
    private final List<Order> orderIndexSortedById = new ArrayList<>();       // index for searching
    private final StackADT<Order> undoStack = new ArrayStack<>();             // undo last confirm

    public OrderProcessor(Inventory inv) { this.inventory = inv; }

    public void enqueue(Order o){ orderQueue.enqueue(o); }

    public Optional<Order> processNextOrderByTitle() {
        if (orderQueue.isEmpty()) return Optional.empty();
        Order o = orderQueue.dequeue();

        // 1) stock check
        for (OrderItem it : o.items) {
            if (!inventory.hasStock(it.book.isbn, it.quantity)) {
                o.status = OrderStatus.CANCELLED;
                return Optional.of(o);
            }
        }
        // 2) consume stock
        for (OrderItem it : o.items) inventory.consume(it.book.isbn, it.quantity);

        // 3) sort items by title (stable)
        Stats s = new Stats();
        OrderItem[] arr = o.items.toArray(new OrderItem[0]);
        Sorts.mergeSort(arr, java.util.Comparator.comparing(x -> x.book.title), s);
        o.items.clear();
        o.items.addAll(Arrays.asList(arr));

        // 4) confirm + index + undo
        o.status = OrderStatus.CONFIRMED;
        orderIndexSortedById.add(o);
        orderIndexSortedById.sort(Comparator.comparing(or -> or.id)); // simple; acceptable for prototype
        undoStack.push(o);

        return Optional.of(o);
    }

    public boolean undoLastConfirm() {
        if (undoStack.isEmpty()) return false;
        Order last = undoStack.pop();
        last.status = OrderStatus.NEW;
        orderIndexSortedById.remove(last);
        return true;
    }

    // ===== Searching APIs =====

    public Optional<Order> findByIdBinary(String orderId, Stats s) {
        int idx = Searches.binary(orderIndexSortedById,
                new Order(orderId, "", ""), Comparator.comparing(or -> or.id), s);
        return idx >= 0 ? Optional.of(orderIndexSortedById.get(idx)) : Optional.empty();
    }

    public Optional<Order> findByIdLinear(String orderId, Stats s) {
        int idx = Searches.linear(orderIndexSortedById,
                new Order(orderId, "", ""), Comparator.comparing(or -> or.id), s);
        return idx >= 0 ? Optional.of(orderIndexSortedById.get(idx)) : Optional.empty();
    }

    // ===== Helpers for GUI/CLI =====
    public int queueSize(){ return orderQueue.size(); }
    public List<Order> allOrders(){ return Collections.unmodifiableList(orderIndexSortedById); }
    public static String itemsToString(Order o){
        return o.items.stream().map(it -> it.book.title + " x" + it.quantity)
                .collect(Collectors.joining(", "));
    }
}
