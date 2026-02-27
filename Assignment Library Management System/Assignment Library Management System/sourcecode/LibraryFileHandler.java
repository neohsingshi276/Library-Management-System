import java.io.*;
import java.util.ArrayList;

public class LibraryFileHandler {
    private static final String FILENAME = "books.csv";

    // Save book data to file
    public static void saveToFile(ArrayList<Book> books) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILENAME))) {
            for (Book book : books) {
                // Write book information to CSV
                writer.write(String.format("%s,%s,%s,%b,%s\n",
                        book.getTitle(), book.getAuthor(), book.getISBN(),
                        book.isAvailability(),
                        book.isAvailability() ? "" : book.getBorrower())); // Only store borrower if not available
            }
        }
    }

    // Load book data from file
    public static ArrayList<Book> loadFromFile() throws IOException {
        ArrayList<Book> books = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILENAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                // Create a new book object from the CSV data
                Book book = new Book(parts[0], parts[1], parts[2]);
                
                // Set availability and borrower based on the file data
                boolean isAvailable = Boolean.parseBoolean(parts[3]);
                book.setAvailability(isAvailable);
                if (!isAvailable) {
                    book.setBorrower(parts[4]); // Set the borrower if the book is not available
                    book.setBorrowed(true); // Mark as borrowed
                }
                
                books.add(book); // Add the book to the list
            }
        }
        return books;
    }
}
