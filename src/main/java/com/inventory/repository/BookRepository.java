package com.inventory.repository;

import com.inventory.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleContainingIgnoreCase(String title);

    List<Book> findByAuthorContainingIgnoreCase(String author);

    List<Book> findByGenreContainingIgnoreCase(String genre);

    Book findByIsbn(String isbn);

    @Query("SELECT b FROM Book b WHERE " +
           "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.genre) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.publisher) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Book> searchBooksByKeyword(@Param("keyword") String keyword);

    @Query("SELECT b FROM Book b WHERE " +
           "(:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:author IS NULL OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%'))) AND " +
           "(:genre IS NULL OR LOWER(b.genre) LIKE LOWER(CONCAT('%', :genre, '%'))) AND " +
           "(:publisher IS NULL OR LOWER(b.publisher) LIKE LOWER(CONCAT('%', :publisher, '%'))) AND " +
           "(:isbn IS NULL OR b.isbn = :isbn) AND " +
           "(:year IS NULL OR b.publicationYear = :year) AND " +
           "(:inStock IS NULL OR (b.quantity > 0) = :inStock)")
    List<Book> searchBooksAdvanced(@Param("title") String title, @Param("author") String author,
                                  @Param("genre") String genre, @Param("publisher") String publisher,
                                  @Param("isbn") String isbn, @Param("year") Integer year,
                                  @Param("inStock") Boolean inStock);

    @Query("SELECT COUNT(b) FROM Book b")
    long countTotalBooks();

    @Query("SELECT COUNT(b) FROM Book b WHERE b.quantity > 0")
    long countAvailableBooks();

    @Query("SELECT COUNT(b) FROM Book b WHERE b.quantity <= :threshold AND b.quantity > 0")
    long countLowStockBooks(@Param("threshold") int threshold);

    @Query("SELECT COUNT(b) FROM Book b WHERE b.quantity = 0")
    long countOutOfStockBooks();

    @Query("SELECT b FROM Book b WHERE b.quantity <= :threshold ORDER BY b.quantity ASC")
    List<Book> findBooksNeedingRestock(@Param("threshold") int threshold);

    @Query("SELECT b FROM Book b WHERE b.quantity > 0 ORDER BY b.quantity ASC")
    List<Book> findAvailableBooks();

    @Query("SELECT b FROM Book b WHERE b.quantity = 0 ORDER BY b.title ASC")
    List<Book> findOutOfStockBooks();

    @Query("SELECT b.genre, COUNT(b) FROM Book b GROUP BY b.genre ORDER BY COUNT(b) DESC")
    List<Object[]> getBooksByGenre();

    @Query("SELECT b.publicationYear, COUNT(b) FROM Book b WHERE b.publicationYear IS NOT NULL GROUP BY b.publicationYear ORDER BY b.publicationYear DESC")
    List<Object[]> getBooksByPublicationYear();

    @Query("SELECT " +
           "CASE " +
           "WHEN b.quantity = 0 THEN 'Out of Stock' " +
           "WHEN b.quantity <= 2 THEN 'Low Stock' " +
           "ELSE 'In Stock' END as stockStatus, " +
           "COUNT(b) " +
           "FROM Book b GROUP BY " +
           "CASE " +
           "WHEN b.quantity = 0 THEN 'Out of Stock' " +
           "WHEN b.quantity <= 2 THEN 'Low Stock' " +
           "ELSE 'In Stock' END")
    List<Object[]> getBooksByStockStatus();

    @Query("SELECT b, COUNT(br) as borrowCount FROM Book b " +
           "LEFT JOIN b.borrowingRecords br WHERE br.status IN ('ACTIVE', 'RETURNED') " +
           "GROUP BY b ORDER BY borrowCount DESC")
    List<Object[]> findHighDemandBooks();

    @Query("SELECT b, COUNT(br) as borrowCount FROM Book b " +
           "LEFT JOIN b.borrowingRecords br WHERE br.status IN ('ACTIVE', 'RETURNED') " +
           "GROUP BY b HAVING COUNT(br) = 0 ORDER BY b.title ASC")
    List<Object[]> findLowCirculationBooks();

    @Query("SELECT b.genre, AVG(b.price) as avgPrice, COUNT(b) as bookCount FROM Book b " +
           "WHERE b.genre IS NOT NULL GROUP BY b.genre ORDER BY bookCount DESC")
    List<Object[]> getGenrePerformance();

    @Query("SELECT " +
           "CASE " +
           "WHEN b.quantity = 0 THEN 'Out of Stock' " +
           "WHEN b.quantity <= 2 THEN 'Low Stock' " +
           "WHEN b.quantity <= 5 THEN 'Medium Stock' " +
           "ELSE 'High Stock' END as stockLevel, " +
           "COUNT(b) " +
           "FROM Book b GROUP BY " +
           "CASE " +
           "WHEN b.quantity = 0 THEN 'Out of Stock' " +
           "WHEN b.quantity <= 2 THEN 'Low Stock' " +
           "WHEN b.quantity <= 5 THEN 'Medium Stock' " +
           "ELSE 'High Stock' END")
    List<Object[]> getStockLevelDistribution();
}
