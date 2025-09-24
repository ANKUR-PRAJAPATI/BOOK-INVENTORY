package com.inventory.controller;

import com.inventory.entity.Book;
import com.inventory.service.BookService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
public class BookController {
    
    @Autowired
    private BookService bookService;
    
    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks() {
        List<Book> books = bookService.getAllBooks();
        return ResponseEntity.ok(books);
    }
    
    // Support trailing slash variant
    @GetMapping("/")
    public ResponseEntity<List<Book>> getAllBooksSlash() {
        List<Book> books = bookService.getAllBooks();
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        Optional<Book> book = bookService.getBookById(id);
        return book.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<Book> getBookByIsbn(@PathVariable String isbn) {
        Optional<Book> book = bookService.getBookByIsbn(isbn);
        return book.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<Book> createBook(@Valid @RequestBody Book book) {
        try {
            Book savedBook = bookService.saveBook(book);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedBook);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Support trailing slash variant for create
    @PostMapping("/")
    public ResponseEntity<Book> createBookSlash(@Valid @RequestBody Book book) {
        try {
            Book savedBook = bookService.saveBook(book);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedBook);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable Long id, @Valid @RequestBody Book bookDetails) {
        Book updatedBook = bookService.updateBook(id, bookDetails);
        if (updatedBook != null) {
            return ResponseEntity.ok(updatedBook);
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        boolean deleted = bookService.deleteBook(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<Book>> searchBooks(@RequestParam String keyword) {
        List<Book> books = bookService.searchBooks(keyword);
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/author/{author}")
    public ResponseEntity<List<Book>> getBooksByAuthor(@PathVariable String author) {
        List<Book> books = bookService.getBooksByAuthor(author);
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/title/{title}")
    public ResponseEntity<List<Book>> getBooksByTitle(@PathVariable String title) {
        List<Book> books = bookService.getBooksByTitle(title);
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<Book>> getBooksByGenre(@PathVariable String genre) {
        List<Book> books = bookService.getBooksByGenre(genre);
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/publisher/{publisher}")
    public ResponseEntity<List<Book>> getBooksByPublisher(@PathVariable String publisher) {
        List<Book> books = bookService.getBooksByPublisher(publisher);
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/year/{year}")
    public ResponseEntity<List<Book>> getBooksByPublicationYear(@PathVariable int year) {
        List<Book> books = bookService.getBooksByPublicationYear(year);
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/in-stock")
    public ResponseEntity<List<Book>> getBooksInStock() {
        List<Book> books = bookService.getBooksInStock();
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/out-of-stock")
    public ResponseEntity<List<Book>> getBooksOutOfStock() {
        List<Book> books = bookService.getBooksOutOfStock();
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/low-stock")
    public ResponseEntity<List<Book>> getBooksWithLowStock(@RequestParam(defaultValue = "5") Integer threshold) {
        List<Book> books = bookService.getBooksWithLowStock(threshold);
        return ResponseEntity.ok(books);
    }

    @GetMapping(value = "/export", produces = "text/csv")
    public ResponseEntity<String> exportBooksCsv() {
        List<Book> books = bookService.getAllBooks();
        StringBuilder sb = new StringBuilder();
        // Header
        sb.append("id,title,author,isbn,publisher,publicationYear,genre,quantity,price,description\n");
        // Rows
        for (Book b : books) {
            sb.append(safe(b.getId()))
              .append(',').append(csvEscape(b.getTitle()))
              .append(',').append(csvEscape(b.getAuthor()))
              .append(',').append(csvEscape(b.getIsbn()))
              .append(',').append(csvEscape(b.getPublisher()))
              .append(',').append(safe(b.getPublicationYear()))
              .append(',').append(csvEscape(b.getGenre()))
              .append(',').append(safe(b.getQuantity()))
              .append(',').append(safe(b.getPrice()))
              .append(',').append(csvEscape(b.getDescription()))
              .append('\n');
        }
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=books.csv")
                .body(sb.toString());
    }

    private static String csvEscape(String v) {
        if (v == null) return "";
        String escaped = v.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\n") || escaped.contains("\r") || escaped.contains("\"")) {
            return '"' + escaped + '"';
        }
        return escaped;
    }

    private static String safe(Object v) {
        return v == null ? "" : String.valueOf(v);
    }
    
    @PutMapping("/{id}/quantity")
    public ResponseEntity<Book> updateBookQuantity(@PathVariable Long id, @RequestParam Integer quantity) {
        Book updatedBook = bookService.updateBookQuantity(id, quantity);
        if (updatedBook != null) {
            return ResponseEntity.ok(updatedBook);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PutMapping("/{id}/add-stock")
    public ResponseEntity<Book> addStock(@PathVariable Long id, @RequestParam Integer quantity) {
        Book updatedBook = bookService.addStock(id, quantity);
        if (updatedBook != null) {
            return ResponseEntity.ok(updatedBook);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PutMapping("/{id}/remove-stock")
    public ResponseEntity<Book> removeStock(@PathVariable Long id, @RequestParam Integer quantity) {
        Book updatedBook = bookService.removeStock(id, quantity);
        if (updatedBook != null) {
            return ResponseEntity.ok(updatedBook);
        }
        return ResponseEntity.notFound().build();
    }
}
