package bookstore.model;

import java.util.HashMap;
import java.util.Map;

public class Inventory {
    private final Map<String, Book> byIsbn = new HashMap<>();

    public void add(Book b){ byIsbn.put(b.isbn, b); }
    public Book get(String isbn){ return byIsbn.get(isbn); }

    public boolean hasStock(String isbn, int qty){
        Book b = byIsbn.get(isbn);
        return b != null && b.stock >= qty;
    }
    public void consume(String isbn, int qty){
        Book b = byIsbn.get(isbn);
        if (b != null) b.stock -= qty;
    }
}
