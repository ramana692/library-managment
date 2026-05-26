package com.example.library.controller;

import com.example.library.model.Book;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/books")
public class BookController {
    
    private List<Book> books = new ArrayList<>();
    
    public BookController() {
        initializeSampleData();
    }
    
    private void initializeSampleData() {
        // Enhanced sample data with more authors and years for better statistics
        books.add(new Book(1L, "The Great Gatsby", "F. Scott Fitzgerald", 1925, "Fiction"));
        books.add(new Book(2L, "To Kill a Mockingbird", "Harper Lee", 1960, "Fiction"));
        books.add(new Book(3L, "1984", "George Orwell", 1949, "Dystopian"));
        books.add(new Book(4L, "Pride and Prejudice", "Jane Austen", 1813, "Romance"));
        books.add(new Book(5L, "The Catcher in the Rye", "J.D. Salinger", 1951, "Fiction"));
        books.add(new Book(6L, "Brave New World", "Aldous Huxley", 1932, "Dystopian"));
        books.add(new Book(7L, "Animal Farm", "George Orwell", 1945, "Dystopian"));
        books.add(new Book(8L, "Sense and Sensibility", "Jane Austen", 1811, "Romance"));
        books.add(new Book(9L, "The Old Man and the Sea", "Ernest Hemingway", 1952, "Fiction"));
        books.add(new Book(10L, "For Whom the Bell Tolls", "Ernest Hemingway", 1940, "Fiction"));
        books.add(new Book(11L, "Fahrenheit 451", "Ray Bradbury", 1953, "Dystopian"));
        books.add(new Book(12L, "The Hobbit", "J.R.R. Tolkien", 1937, "Fantasy"));
        books.add(new Book(13L, "The Lord of the Rings", "J.R.R. Tolkien", 1954, "Fantasy"));
        books.add(new Book(14L, "Emma", "Jane Austen", 1815, "Romance"));
        books.add(new Book(15L, "The Sun Also Rises", "Ernest Hemingway", 1926, "Fiction"));
        books.add(new Book(16L, "Sense and Sensibility", "Jane Austen", 1811, "Romance"));
        books.add(new Book(18L, "Fahrenheit 451", "Ray Bradbury", 1953, "Dystopian"));
        books.add(new Book(19L, "The Hobbit", "J.R.R. Tolkien", 1937, "Fantasy"));
        books.add(new Book(20L, "The Lord of the Rings", "J.R.R. Tolkien", 1954, "Fantasy"));
        books.add(new Book(21L, "Emma", "Jane Austen", 1815, "Romance"));
    }
    
    // ========== EXISTING ENDPOINTS ==========
    
    @GetMapping
    public List<Book> getAllBooks() {
        return books;
    }
    
    @GetMapping("/{id}")
    public Book getBookById(@PathVariable Long id) {
        return books.stream()
                .filter(book -> book.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
    
    @GetMapping("/search")
    public List<Book> searchBooksByAuthor(@RequestParam String author) {
        return books.stream()
                .filter(book -> book.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    @GetMapping("/genre/{genre}")
    public List<Book> getBooksByGenre(@PathVariable String genre) {
        return books.stream()
                .filter(book -> book.getGenre().equalsIgnoreCase(genre))
                .collect(Collectors.toList());
    }
    
    // ========== NEW STATISTICAL ENDPOINTS ==========
    
    /**
     * 1. Publication Year Statistics
     * Compute and return statistical insights about publication years
     */
    @GetMapping("/stats/publication")
    public Map<String, Object> getPublicationStats() {
        List<Integer> years = books.stream()
                .map(Book::getPublicationYear)
                .sorted()
                .collect(Collectors.toList());
        
        // Basic statistics
        int earliest = years.get(0);
        int latest = years.get(years.size() - 1);
        double mean = years.stream().mapToInt(Integer::intValue).average().orElse(0);
        
        // Median calculation
        double median;
        int size = years.size();
        if (size % 2 == 0) {
            median = (years.get(size/2 - 1) + years.get(size/2)) / 2.0;
        } else {
            median = years.get(size/2);
        }
        
        // Standard deviation
        double variance = years.stream()
                .mapToDouble(year -> Math.pow(year - mean, 2))
                .average().orElse(0);
        double stdDev = Math.sqrt(variance);
        
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("timestamp", LocalDateTime.now().toString());
        stats.put("totalBooks", years.size());
        stats.put("earliestPublicationYear", earliest);
        stats.put("latestPublicationYear", latest);
        stats.put("averagePublicationYear", Math.round(mean * 100.0) / 100.0);
        stats.put("medianPublicationYear", median);
        stats.put("standardDeviation", Math.round(stdDev * 100.0) / 100.0);
        stats.put("publicationYearRange", latest - earliest);
        stats.put("allPublicationYears", years);
        
        return stats;
    }
    
    /**
     * 2. Author Frequency Analytics
     * Compute and return top 5 authors with highest number of books
     */
    @GetMapping("/analytics/authorFrequency")
    public Map<String, Object> getAuthorFrequency() {
        Map<String, Long> authorCounts = books.stream()
                .collect(Collectors.groupingBy(
                    Book::getAuthor, 
                    Collectors.counting()
                ));
        
        List<Map<String, Object>> topAuthors = authorCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(entry -> {
                    Map<String, Object> authorInfo = new HashMap<>();
                    authorInfo.put("author", entry.getKey());
                    authorInfo.put("bookCount", entry.getValue());
                    authorInfo.put("percentage", Math.round((entry.getValue() * 100.0 / books.size()) * 100.0) / 100.0 + "%");
                    return authorInfo;
                })
                .collect(Collectors.toList());
        
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("timestamp", LocalDateTime.now().toString());
        result.put("totalUniqueAuthors", authorCounts.size());
        result.put("totalBooks", books.size());
        result.put("topAuthors", topAuthors);
        result.put("allAuthorCounts", authorCounts);
        
        return result;
    }
    
    /**
     * 3. CPU-Intensive Computation
     * Simulate heavy computation with user-specified iterations
     */
    @GetMapping("/compute/heavyIterations")
    public Map<String, Object> computeHeavyIterations(
            @RequestParam(defaultValue = "10000") int iterations) {
        
        long startTime = System.currentTimeMillis();
        
        // CPU-intensive computation using streams and arithmetic loops
        double complexityScore = IntStream.range(1, iterations + 1)
                .parallel() // Use parallel stream for heavier computation
                .mapToDouble(i -> 
                    books.stream()
                         .mapToDouble(book -> 
                             Math.sqrt(book.getPublicationYear() * (i % 9973))
                         )
                         .sum()
                )
                .sum();
        
        long endTime = System.currentTimeMillis();
        long computationTime = endTime - startTime;
        
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("timestamp", LocalDateTime.now().toString());
        result.put("iterations", iterations);
        result.put("computationTimeMs", computationTime);
        result.put("complexityScore", Math.round(complexityScore * 100.0) / 100.0);
        result.put("booksProcessed", books.size());
        result.put("operationsPerSecond", Math.round((iterations * books.size()) / (computationTime / 1000.0)));
        result.put("message", String.format("Computed %d iterations across %d books", iterations, books.size()));
        
        return result;
    }
}