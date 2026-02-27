import java.io.*;
import java.util.ArrayList;

public class Library {
    private ArrayList<Book> books;

    public Library() {
        this.books = new ArrayList<>();
    }

    // Add a book to the library
    public void addBook(Book book) {
        books.add(book);
    }

    // Search for books (by title, author, or ISBN)
    public ArrayList<Book> searchBooks(String query) {
        ArrayList<Book> results = new ArrayList<>();
        for (Book book : books) {
            if (book.getTitle().contains(query) || 
                book.getAuthor().contains(query) || 
                book.getISBN().contains(query)) {
                results.add(book);
            }
        }
        return results;
    }

    // Remove a book from the library (by ISBN)
    public boolean removeBook(String ISBN) {
        return books.removeIf(book -> book.getISBN().equals(ISBN));
    }

    // Display information of all books
    public String displayBooks() {
        StringBuilder builder = new StringBuilder();
        for (Book book : books) {
            builder.append(book.getDetails()).append("\n");
        }
        return builder.toString();
    }

    // Get the list of books
    public ArrayList<Book> getBooks() {
        return books;
    }

    // Save book data to a CSV file
    public void saveToFile(String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (Book book : books) {
                writer.write(book.getTitle() + "," + book.getAuthor() + "," + book.getISBN() + "," + 
                             (book.isAvailability() ? "1" : "0") + "," + 
                             (book.getBorrower() == null ? "None" : book.getBorrower()) + "," + 
                             (book.isBorrowed() ? "1" : "0"));
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Load book data from a CSV file
    public void loadFromFile(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 6) {
                    String title = data[0];
                    String author = data[1];
                    String isbn = data[2];
                    boolean isAvailable = data[3].equals("1"); // '1' means available, '0' means unavailable
                    String borrower = data[4]; // Borrower

                    boolean isBorrowed = data[5].equals("1"); // '1' means borrowed, '0' means not borrowed

                    Book book = new Book(title, author, isbn);
                    book.setAvailability(isAvailable);
                    book.setBorrower(borrower.equals("None") ? null : borrower); // Handle null borrower
                    book.setBorrowed(isBorrowed);
                    books.add(book);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

