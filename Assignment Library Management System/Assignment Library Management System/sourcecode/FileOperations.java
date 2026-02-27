import java.io.*;
import java.util.List;

public class FileOperations {

    // Load book data from a file
    public static void loadBooks(Library library, String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] details = line.split(",");
                if (details.length == 3) {
                    String title = details[0];
                    String author = details[1];
                    String isbn = details[2];
                    library.addBook(new Book(title, author, isbn));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Save book data to a file
    public static void saveBooks(Library library, String filePath) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (Book book : library.getBooks()) {
                bw.write(book.getTitle() + "," + book.getAuthor() + "," + book.getISBN() + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

