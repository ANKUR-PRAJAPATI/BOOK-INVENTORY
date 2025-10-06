package com.inventory.service;

import com.inventory.entity.Book;
import com.inventory.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    @Transactional(readOnly = true)
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Book> searchBooks(String keyword) {
        return bookRepository.searchBooksByKeyword(keyword);
    }

    @Transactional(readOnly = true)
    public List<Book> searchBooksAdvanced(String title, String author, String genre,
                                         String publisher, String isbn, Integer year,
                                         Boolean inStock) {
        return bookRepository.searchBooksAdvanced(title, author, genre, publisher, isbn, year, inStock);
    }

    public Book createBook(Book book) {
        return bookRepository.save(book);
    }

    public Book updateBook(Long id, Book bookDetails) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));

        book.setTitle(bookDetails.getTitle());
        book.setAuthor(bookDetails.getAuthor());
        book.setIsbn(bookDetails.getIsbn());
        book.setPublisher(bookDetails.getPublisher());
        book.setPublicationYear(bookDetails.getPublicationYear());
        book.setGenre(bookDetails.getGenre());
        book.setQuantity(bookDetails.getQuantity());
        book.setPrice(bookDetails.getPrice());
        book.setDescription(bookDetails.getDescription());

        return bookRepository.save(book);
    }

    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));

        bookRepository.delete(book);
    }

    @Transactional(readOnly = true)
    public long getTotalBookCount() {
        return bookRepository.countTotalBooks();
    }

    @Transactional(readOnly = true)
    public long getAvailableBookCount() {
        return bookRepository.countAvailableBooks();
    }

    @Transactional(readOnly = true)
    public long getLowStockBookCount(int threshold) {
        return bookRepository.countLowStockBooks(threshold);
    }

    @Transactional(readOnly = true)
    public long getOutOfStockBookCount() {
        return bookRepository.countOutOfStockBooks();
    }

    @Transactional(readOnly = true)
    public List<Book> getAvailableBooks() {
        return bookRepository.findAvailableBooks();
    }

    @Transactional(readOnly = true)
    public List<Book> getOutOfStockBooks() {
        return bookRepository.findOutOfStockBooks();
    }

    @Transactional(readOnly = true)
    public List<Book> getBooksNeedingRestock(int threshold) {
        return bookRepository.findBooksNeedingRestock(threshold);
    }

    @Transactional(readOnly = true)
    public List<Book> getBooksByGenre(String genre) {
        return bookRepository.findByGenreContainingIgnoreCase(genre);
    }

    @Transactional(readOnly = true)
    public List<Book> getBooksByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author);
    }

    @Transactional(readOnly = true)
    public Book getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    public Book addStock(Long bookId, int quantity) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));

        book.setQuantity(book.getQuantity() + quantity);
        return bookRepository.save(book);
    }

    public Book removeStock(Long bookId, int quantity) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));

        int newQuantity = book.getQuantity() - quantity;
        if (newQuantity < 0) {
            throw new RuntimeException("Cannot remove more stock than available");
        }

        book.setQuantity(newQuantity);
        return bookRepository.save(book);
    }

    @Transactional(readOnly = true)
    public List<Object[]> getBooksByGenre() {
        return bookRepository.getBooksByGenre();
    }

    @Transactional(readOnly = true)
    public List<Object[]> getBooksByPublicationYear() {
        return bookRepository.getBooksByPublicationYear();
    }

    @Transactional(readOnly = true)
    public List<Object[]> getBooksByStockStatus() {
        return bookRepository.getBooksByStockStatus();
    }

    @Transactional(readOnly = true)
    public List<Object[]> getHighDemandBooks() {
        return bookRepository.findHighDemandBooks();
    }

    @Transactional(readOnly = true)
    public List<Object[]> getLowCirculationBooks() {
        return bookRepository.findLowCirculationBooks();
    }

    @Transactional(readOnly = true)
    public List<Object[]> getGenrePerformance() {
        return bookRepository.getGenrePerformance();
    }

    @Transactional(readOnly = true)
    public List<Object[]> getStockLevelDistribution() {
        return bookRepository.getStockLevelDistribution();
    }
}
