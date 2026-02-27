import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.util.ArrayList;

public class LibraryManagementSystem extends Application {
    private Library library = new Library();
    private final String dataFile = "/Users/joymin/Desktop/Projects/LibraryManagementSystem/books.csv"; // File to save book data
    private ObservableList<Book> bookData; // Book data for the table

    @Override
    public void start(Stage primaryStage) {
        // Load book data
        library.loadFromFile(dataFile);
        bookData = FXCollections.observableArrayList(library.getBooks());

        // Main layout
        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 20; -fx-spacing: 10;");

        // Title
        Label titleLabel = new Label("Library Management System");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Search box and button
        TextField searchField = new TextField();
        searchField.setPromptText("Enter book title, author, or ISBN to search books");
        Button searchButton = new Button("Search");

        // Table view
        TableView<Book> tableView = new TableView<>();
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Define columns
        TableColumn<Book, String> titleColumn = new TableColumn<>("Book Title");
        titleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTitle()));

        TableColumn<Book, String> authorColumn = new TableColumn<>("Author");
        authorColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAuthor()));

        TableColumn<Book, String> isbnColumn = new TableColumn<>("ISBN");
        isbnColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getISBN()));

        TableColumn<Book, String> availabilityColumn = new TableColumn<>("Available for Borrowing");
        availabilityColumn.setCellValueFactory(data -> 
                new SimpleStringProperty(data.getValue().isAvailability() ? "Yes" : "No"));

        TableColumn<Book, String> statusColumn = new TableColumn<>("Borrowing Status");
        statusColumn.setCellValueFactory(data -> 
                new SimpleStringProperty(data.getValue().isBorrowed() ? "Borrowed" : "Not Borrowed"));

        TableColumn<Book, String> borrowerColumn = new TableColumn<>("Borrower");
        borrowerColumn.setCellValueFactory(data -> 
                new SimpleStringProperty(data.getValue().getBorrower() == null ? "None" : data.getValue().getBorrower()));
        tableView.getColumns().add(borrowerColumn);

        // Action column
        TableColumn<Book, Void> actionColumn = new TableColumn<>("Actions");
        actionColumn.setCellFactory(getActionCellFactory(tableView));

        tableView.getColumns().addAll(titleColumn, authorColumn, isbnColumn, availabilityColumn, statusColumn, actionColumn);
        tableView.setItems(bookData);

        // Search logic
        searchButton.setOnAction(e -> {
            String query = searchField.getText();
            ArrayList<Book> results = library.searchBooks(query);
            if (results.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "No relevant books found!");
                alert.show();
            } else {
                bookData.setAll(results); // Update table data
            }
        });

        // Add book button
        Button addButton = new Button("Add Book");
        addButton.setOnAction(e -> {
            // Create a new window
            Stage addBookStage = new Stage();
            addBookStage.setTitle("Add New Book");

            // New layout
            VBox layout1 = new VBox(10);
            layout1.setStyle("-fx-padding: 20; -fx-spacing: 10;");

            // Input fields
            TextField titleField = new TextField();
            titleField.setPromptText("Book Title");

            TextField authorField = new TextField();
            authorField.setPromptText("Author");

            TextField isbnField = new TextField();
            isbnField.setPromptText("ISBN");

            CheckBox availabilityCheckBox = new CheckBox("Available for Borrowing");
            availabilityCheckBox.setSelected(true); // Default to available

            Label messageLabel = new Label(); // Display message

            // Confirm button
            Button confirmButton = new Button("Confirm");
            confirmButton.setOnAction(event -> {
                String title = titleField.getText().trim();
                String author = authorField.getText().trim();
                String isbn = isbnField.getText().trim();
                boolean isAvailable = availabilityCheckBox.isSelected();

                if (title.isEmpty() || author.isEmpty() || isbn.isEmpty()) {
                    messageLabel.setText("All fields must be filled!");
                    return;
                }

                boolean isDuplicate = library.getBooks().stream()
                        .anyMatch(book -> book.getISBN().equals(isbn));
                if (isDuplicate) {
                    messageLabel.setText("ISBN already exists, cannot be duplicated!");
                    return;
                }

                Book newBook = new Book(title, author, isbn);
                newBook.setAvailability(isAvailable);
                library.addBook(newBook);
                bookData.add(newBook); // Update table data

                messageLabel.setText("Book added successfully!");
            });

            Button closeButton = new Button("Close");
            closeButton.setOnAction(event -> addBookStage.close());

            layout1.getChildren().addAll(
                    new Label("Please enter book information:"),
                    titleField,
                    authorField,
                    isbnField,
                    availabilityCheckBox,
                    messageLabel,
                    confirmButton,
                    closeButton
            );

            Scene scene = new Scene(layout1, 300, 300);
            addBookStage.setScene(scene);
            addBookStage.show();
        });

        // Layout
        layout.getChildren().addAll(titleLabel, searchField, searchButton, tableView, addButton);

        // Set scene
        Scene scene = new Scene(layout, 600, 400);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Library Management System");
        primaryStage.show();

        // Save data when the program exits
        primaryStage.setOnCloseRequest(event -> library.saveToFile(dataFile));
    }

    // Generate cell factory for action column
    private Callback<TableColumn<Book, Void>, TableCell<Book, Void>> getActionCellFactory(TableView<Book> tableView) {
        return param -> new TableCell<Book, Void>() {
            private final Button actionButton = new Button();

            {
                actionButton.setOnAction(event -> {
                    Book book = getTableView().getItems().get(getIndex());

                    if (book.isAvailability() && !book.isBorrowed()) {
                        // Borrow action: pop up input dialog
                        TextInputDialog dialog = new TextInputDialog();
                        dialog.setTitle("Borrow Book");
                        dialog.setHeaderText("Enter borrower's name");
                        dialog.setContentText("Borrower:");

                        dialog.showAndWait().ifPresent(borrower -> {
                            if (borrower.trim().isEmpty()) {
                                Alert alert = new Alert(Alert.AlertType.WARNING, "Borrower's name cannot be empty!");
                                alert.show();
                                return;
                            }

                            book.setBorrowed(true); // Set to borrowed
                            book.setBorrower(borrower); // Save borrower info
                            actionButton.setText("Return");
                            tableView.refresh(); // Refresh table
                        });
                    } else if (book.isAvailability() && book.isBorrowed()) {
                        // Return action
                        book.setBorrowed(false); // Set to not borrowed
                        book.setBorrower(null); // Clear borrower info
                        actionButton.setText("Borrow");
                        tableView.refresh(); // Refresh table
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Book book = getTableView().getItems().get(getIndex());
                    if (book.isAvailability()) {
                        actionButton.setText(book.isBorrowed() ? "Return" : "Borrow");
                        setGraphic(actionButton);
                    } else {
                        setGraphic(null); // Do not display button
                    }
                }
            }
        };
    }

    public static void main(String[] args) {
        launch(args);
    }
}
