package com.inventory.repository;

import com.inventory.entity.BorrowingRecord;
import com.inventory.entity.User;
import com.inventory.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BorrowingRepository extends JpaRepository<BorrowingRecord, Long> {

    // Find active borrowings for a user
    @Query("SELECT br FROM BorrowingRecord br WHERE br.user = :user AND br.status = 'ACTIVE'")
    List<BorrowingRecord> findActiveBorrowingsByUser(@Param("user") User user);

    // Find active borrowings for a book
    @Query("SELECT br FROM BorrowingRecord br WHERE br.book = :book AND br.status = 'ACTIVE'")
    List<BorrowingRecord> findActiveBorrowingsByBook(@Param("book") Book book);

    // Find overdue borrowings
    @Query("SELECT br FROM BorrowingRecord br WHERE br.status = 'ACTIVE' AND br.dueDate < :currentDate")
    List<BorrowingRecord> findOverdueBorrowings(@Param("currentDate") LocalDateTime currentDate);

    // Find borrowings by status
    List<BorrowingRecord> findByStatus(BorrowingRecord.BorrowingStatus status);

    // Find borrowings by user
    List<BorrowingRecord> findByUser(User user);

    // Find borrowings by book
    List<BorrowingRecord> findByBook(Book book);

    // Count active borrowings for a user
    @Query("SELECT COUNT(br) FROM BorrowingRecord br WHERE br.user = :user AND br.status = 'ACTIVE'")
    long countActiveBorrowingsByUser(@Param("user") User user);

    // Count overdue borrowings for a user
    @Query("SELECT COUNT(br) FROM BorrowingRecord br WHERE br.user = :user AND br.status = 'ACTIVE' AND br.dueDate < :currentDate")
    long countOverdueBorrowingsByUser(@Param("user") User user, @Param("currentDate") LocalDateTime currentDate);

    // Check if a book is currently borrowed by a user
    @Query("SELECT br FROM BorrowingRecord br WHERE br.user = :user AND br.book = :book AND br.status = 'ACTIVE'")
    Optional<BorrowingRecord> findActiveBorrowingByUserAndBook(@Param("user") User user, @Param("book") Book book);

    // Get borrowing history for a user
    @Query("SELECT br FROM BorrowingRecord br WHERE br.user = :user ORDER BY br.borrowDate DESC")
    List<BorrowingRecord> findBorrowingHistoryByUser(@Param("user") User user);

    // Get borrowing history for a book
    @Query("SELECT br FROM BorrowingRecord br WHERE br.book = :book ORDER BY br.borrowDate DESC")
    List<BorrowingRecord> findBorrowingHistoryByBook(@Param("book") Book book);

    // Find borrowings within date range
    @Query("SELECT br FROM BorrowingRecord br WHERE br.borrowDate BETWEEN :startDate AND :endDate")
    List<BorrowingRecord> findBorrowingsInDateRange(@Param("startDate") LocalDateTime startDate,
                                                   @Param("endDate") LocalDateTime endDate);

    // Get statistics
    @Query("SELECT COUNT(br) FROM BorrowingRecord br WHERE br.status = 'ACTIVE'")
    long countActiveBorrowings();

    @Query("SELECT COUNT(br) FROM BorrowingRecord br WHERE br.status = 'OVERDUE'")
    long countOverdueBorrowings();

    @Query("SELECT COUNT(br) FROM BorrowingRecord br WHERE br.status = 'RETURNED'")
    long countReturnedBorrowings();

    // Find most borrowed books
    @Query("SELECT br.book, COUNT(br) as borrowCount FROM BorrowingRecord br " +
           "WHERE br.status IN ('ACTIVE', 'RETURNED') " +
           "GROUP BY br.book ORDER BY borrowCount DESC")
    List<Object[]> findMostBorrowedBooks();

    // Find users with most borrowings
    @Query("SELECT br.user, COUNT(br) as borrowCount FROM BorrowingRecord br " +
           "WHERE br.status IN ('ACTIVE', 'RETURNED') " +
           "GROUP BY br.user ORDER BY borrowCount DESC")
    List<Object[]> findMostActiveBorrowers();
}
