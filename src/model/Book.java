package bookstore.model;

public class Book {
    public final String isbn, title, author;
    public double price;
    public int stock;

    public Book(String isbn, String title, String author, double price, int stock) {
        this.isbn = isbn; this.title = title; this.author = author;
        this.price = price; this.stock = stock;
    }

    @Override
    public String toString() {
        return title + " (" + isbn + "), by " + author + " | $" + price + " | stock=" + stock;
    }
}
