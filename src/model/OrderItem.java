package bookstore.model;

public class OrderItem {
    public final Book book;
    public final int quantity;
    public OrderItem(Book book, int quantity){ this.book = book; this.quantity = quantity; }
    @Override public String toString(){ return book.title + " x" + quantity; }
}
