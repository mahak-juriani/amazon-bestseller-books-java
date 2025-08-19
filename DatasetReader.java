import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class DatasetReader {

    public static List<Book> readBooks(String csvPath) throws IOException {
        List<Book> books = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(csvPath))) {
            String line;
            boolean isHeader = true;

            while ((line = br.readLine()) != null) {
                if (isHeader) { 
                    isHeader = false;
                    continue;
                }
                List<String> fields = parseCsvLine(line);
                if (fields.size() != 7) {
                    continue;
                }

                String title = fields.get(0);
                String author = fields.get(1);
                double rating;
                int reviews;
                int price;
                int year;
                String genre = fields.get(6);

                try {
                    rating = Double.parseDouble(fields.get(2));
                    reviews = Integer.parseInt(fields.get(3));
                    price = Integer.parseInt(fields.get(4));
                    year = Integer.parseInt(fields.get(5));
                } catch (NumberFormatException e) {
                    // skip row if numeric parsing fails
                    continue;
                }

                books.add(new Book(title, author, rating, reviews, price, year, genre));
            }
        }
        return books;
    }


    private static List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        if (line == null || line.isEmpty()) return result;

        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '\"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '\"') {
                    sb.append('\"');
                    i++; 
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        result.add(sb.toString().trim());

        return result.stream()
                .map(DatasetReader::unquote)
                .collect(Collectors.toList());
    }

    private static String unquote(String s) {
        if (s == null) return null;
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            return s.substring(1, s.length() - 1).replace("\"\"", "\"").trim();
        }
        return s;
    }


    public static long countBooksByAuthor(List<Book> books, String author) {
        String a = author.toLowerCase();
        return books.stream().filter(b -> b.getAuthor().toLowerCase().equals(a)).count();
    }

    public static List<String> getAllAuthors(List<Book> books) {
        return books.stream()
                .map(Book::getAuthor)
                .filter(s -> s != null && !s.isEmpty())
                .collect(Collectors.toCollection(() -> new TreeSet<>(String.CASE_INSENSITIVE_ORDER)))
                .stream().collect(Collectors.toList());
    }

    public static List<String> getBooksByAuthor(List<Book> books, String author) {
        String a = author.toLowerCase();
        return books.stream()
                .filter(b -> b.getAuthor().toLowerCase().equals(a))
                .map(Book::getTitle)
                .collect(Collectors.toList());
    }

    public static List<Book> getBooksByRating(List<Book> books, double rating) {
        return books.stream()
                .filter(b -> Double.compare(b.getUserRating(), rating) == 0)
                .collect(Collectors.toList());
    }

    public static LinkedHashMap<String, Integer> getAuthorBookPrices(List<Book> books, String author) {
        String a = author.toLowerCase();
        LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
        books.stream()
                .filter(b -> b.getAuthor().toLowerCase().equals(a))
                .forEach(b -> map.put(b.getTitle(), b.getPrice()));
        return map;
    }
}
