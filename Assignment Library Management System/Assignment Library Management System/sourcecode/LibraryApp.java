import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;

public class LibraryApp extends Application {
    private Library library = new Library(); // Library instance

    @Override
    public void start(Stage primaryStage) {
        // Main layout
        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 20; -fx-spacing: 10;");

        // Title
        Label titleLabel = new Label("Library Management System");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Search field and button
        TextField searchField = new TextField();
        searchField.setPromptText("Enter book title, author, or ISBN to search");
        Button searchButton = new Button("Search");

        TextArea resultArea = new TextArea();
        resultArea.setEditable(false);

        searchButton.setOnAction(e -> {
            String query = searchField.getText();
            ArrayList<Book> results = library.searchBooks(query);
            if (results.isEmpty()) {
                resultArea.setText("No books found!");
            } else {
                StringBuilder resultText = new StringBuilder();
                for (Book book : results) {
                    resultText.append(book.getDetails()).append("\n");
                }
                resultArea.setText(resultText.toString());
            }
        });

        // Add book button
        Button addButton = new Button("Add Book");
        addButton.setOnAction(e -> {
            // Create a new window for adding a book
            Stage addBookStage = new Stage();
            addBookStage.setTitle("Add New Book");

            // Layout for the add book window
            VBox layout1 = new VBox(10);
            layout1.setStyle("-fx-padding: 20; -fx-spacing: 10;");

            // Input fields
            TextField titleField = new TextField();
            titleField.setPromptText("Title");

            TextField authorField = new TextField();
            authorField.setPromptText("Author");

            TextField isbnField = new TextField();
            isbnField.setPromptText("ISBN");

            Label messageLabel = new Label(); // Display messages

            // Confirm button
            Button confirmButton = new Button("Confirm");
            confirmButton.setOnAction(event -> {
                String title = titleField.getText().trim();
                String author = authorField.getText().trim();
                String isbn = isbnField.getText().trim();

                // Input validation
                if (title.isEmpty() || author.isEmpty() || isbn.isEmpty()) {
                    messageLabel.setText("All fields must be filled!");
                    return;
                }

                // Check if ISBN is already present
                boolean isDuplicate = library.getBooks().stream()
                        .anyMatch(book -> book.getISBN().equals(isbn));
                if (isDuplicate) {
                    messageLabel.setText("ISBN already exists, cannot be duplicated!");
                    return;
                }

                // Add book to the library
                Book newBook = new Book(title, author, isbn);
                library.addBook(newBook);

                // Provide feedback
                messageLabel.setText("Book added successfully!");
                resultArea.setText("New book added:\n" + newBook.getDetails());
            });

            // Close button
            Button closeButton = new Button("Close");
            closeButton.setOnAction(event -> addBookStage.close());

            // Add components to layout
            layout1.getChildren().addAll(
                    new Label("Enter book information:"),
                    titleField,
                    authorField,
                    isbnField,
                    messageLabel,
                    confirmButton,
                    closeButton
            );

            // Show the add book window
            Scene scene = new Scene(layout1, 300, 300);
            addBookStage.setScene(scene);
            addBookStage.show();
        });

        // Main layout
        layout.getChildren().addAll(titleLabel, searchField, searchButton, resultArea, addButton);

        // Set the main scene
        Scene scene = new Scene(layout, 600, 400);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Library Management System");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
