public class Book {
    private String title;       // Title of the book
    private String author;      // Author of the book
    private String ISBN;        // ISBN number
    private boolean availability; // Availability status of the book
    private boolean isBorrowed; // Whether the book is borrowed or not
    private String borrower;    // Name of the person who borrowed the book

    // Constructor
    public Book(String title, String author, String ISBN) {
        this.title = title;
        this.author = author;
        this.ISBN = ISBN;
        this.availability = true; // By default, the book is available
        this.borrower = null;
    }

    // Method to borrow the book
    public boolean borrowBook(String borrowerName) {
        if (availability) {
            this.availability = false;
            this.borrower = borrowerName;
            return true;
        }
        return false;
    }

    // Method to return the book
    public boolean returnBook() {
        if (!availability) {
            this.availability = true;
            this.borrower = null;
            return true;
        }
        return false;
    }

    // Method to get the details of the book
    public String getDetails() {
        return "Title: " + title + " | Author: " + author + " | ISBN: " + ISBN +
               " | Available: " + (availability ? "Yes" : "No") +
               (availability ? "" : " | Borrower: " + borrower);
    }

    // Getter and Setter methods
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getISBN() { return ISBN; }
    public boolean isAvailability() { return availability; }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setISBN(String ISBN) {
        this.ISBN = ISBN;
    }

    public void setAvailability(boolean availability) {
        this.availability = availability;
    }

    public boolean isBorrowed() {
        return isBorrowed;
    }

    public void setBorrowed(boolean borrowed) {
        isBorrowed = borrowed;
    }

    public String getBorrower() {
        return borrower;
    }

    public void setBorrower(String borrower) {
        this.borrower = borrower;
    }
}
