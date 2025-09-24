package com.inventory.repository;

import com.inventory.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    
    Optional<Book> findByIsbn(String isbn);
    
    List<Book> findByAuthorContainingIgnoreCase(String author);
    
    List<Book> findByTitleContainingIgnoreCase(String title);
    
    List<Book> findByGenreContainingIgnoreCase(String genre);
    
    List<Book> findByPublisherContainingIgnoreCase(String publisher);
    
    List<Book> findByPublicationYear(int year);
    
    List<Book> findByQuantityGreaterThan(int quantity);
    
    List<Book> findByQuantity(int quantity);
    
    @Query("SELECT b FROM Book b WHERE b.quantity > 0")
    List<Book> findBooksInStock();
    
    @Query("SELECT b FROM Book b WHERE b.quantity = 0")
    List<Book> findBooksOutOfStock();
    
    @Query("SELECT b FROM Book b WHERE b.quantity > 0 AND b.quantity <= :threshold")
    List<Book> findBooksWithLowStock(@Param("threshold") int threshold);
    
    @Query("SELECT b FROM Book b WHERE " +
           "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.genre) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.publisher) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Book> searchBooks(@Param("keyword") String keyword);
}
