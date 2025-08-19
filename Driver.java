import java.io.IOException;
import java.util.*;

public class Driver {
    public static void main(String[] args) {
        final String CSV_PATH = "data.csv"; // ensure this file is present in the working directory
        List<Book> books;

        try {
            books = DatasetReader.readBooks(CSV_PATH);
        } catch (IOException e) {
            System.err.println("Failed to read dataset: " + e.getMessage());
            return;
        }

        System.out.println("Loaded books: " + books.size());

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== Amazon Top 50 Bestsellers (2009–2019) ===");
            System.out.println("1) Total number of books by an author");
            System.out.println("2) List all authors");
            System.out.println("3) List all books by an author");
            System.out.println("4) List books with an exact user rating");
            System.out.println("5) Prices of all books by an author");
            System.out.println("6) Print first N books (peek)");
            System.out.println("0) Exit");
            System.out.print("Choose: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": {
                    System.out.print("Enter author name: ");
                    String author = sc.nextLine().trim();
                    long count = DatasetReader.countBooksByAuthor(books, author);
                    System.out.println("Total books by \"" + author + "\": " + count);
                    break;
                }
                case "2": {
                    List<String> authors = DatasetReader.getAllAuthors(books);
                    System.out.println("Authors (" + authors.size() + "):");
                    authors.forEach(a -> System.out.println(" - " + a));
                    break;
                }
                case "3": {
                    System.out.print("Enter author name: ");
                    String author = sc.nextLine().trim();
                    List<String> titles = DatasetReader.getBooksByAuthor(books, author);
                    if (titles.isEmpty()) {
                        System.out.println("No books found for \"" + author + "\".");
                    } else {
                        System.out.println("Books by \"" + author + "\":");
                        titles.forEach(t -> System.out.println(" - " + t));
                    }
                    break;
                }
                case "4": {
                    System.out.print("Enter exact user rating (e.g., 4.7): ");
                    String ratingStr = sc.nextLine().trim();
                    try {
                        double rating = Double.parseDouble(ratingStr);
                        List<Book> byRating = DatasetReader.getBooksByRating(books, rating);
                        System.out.println("Found " + byRating.size() + " book(s) with rating " + rating + ":");
                        byRating.forEach(Book::printDetails);
                    } catch (NumberFormatException ex) {
                        System.out.println("Invalid rating.");
                    }
                    break;
                }
                case "5": {
                    System.out.print("Enter author name: ");
                    String author = sc.nextLine().trim();
                    LinkedHashMap<String, Integer> prices = DatasetReader.getAuthorBookPrices(books, author);
                    if (prices.isEmpty()) {
                        System.out.println("No books found for \"" + author + "\".");
                    } else {
                        System.out.println("Titles and prices for \"" + author + "\":");
                        prices.forEach((title, price) -> System.out.println(" - " + title + " : $" + price));
                    }
                    break;
                }
                case "6": {
                    System.out.print("Enter N: ");
                    String nStr = sc.nextLine().trim();
                    try {
                        int n = Integer.parseInt(nStr);
                        books.stream().limit(n).forEach(Book::printDetails);
                    } catch (NumberFormatException ex) {
                        System.out.println("Invalid number.");
                    }
                    break;
                }
                case "0":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
