package com.inventory.service;

import com.inventory.entity.BorrowingRecord;
import com.inventory.entity.User;
import com.inventory.entity.Book;
import com.inventory.repository.BorrowingRepository;
import com.inventory.repository.UserRepository;
import com.inventory.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BorrowingService {

    @Autowired
    private BorrowingRepository borrowingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    private static final int DEFAULT_BORROWING_DAYS = 14; // 2 weeks
    private static final int MAX_BOOKS_PER_USER = 5;

    public BorrowingRecord borrowBook(Long userId, Long bookId, Integer days) {
        // Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        // Validate book
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));

        // Check if user can borrow more books
        long activeBorrowings = borrowingRepository.countActiveBorrowingsByUser(user);
        if (activeBorrowings >= MAX_BOOKS_PER_USER) {
            throw new RuntimeException("User has reached maximum borrowing limit of " + MAX_BOOKS_PER_USER + " books");
        }

        // Check if book is available
        // if (!book.isInStock()) {
        //     throw new RuntimeException("Book is currently not available for borrowing");
        // }

        // Check if user already has this book borrowed
        Optional<BorrowingRecord> existingBorrowing =
                borrowingRepository.findActiveBorrowingByUserAndBook(user, book);
        if (existingBorrowing.isPresent()) {
            throw new RuntimeException("User already has this book borrowed");
        }

        // Calculate due date
        LocalDateTime borrowDate = LocalDateTime.now();
        LocalDateTime dueDate = borrowDate.plusDays(days != null ? days : DEFAULT_BORROWING_DAYS);

        // Create borrowing record
        BorrowingRecord borrowingRecord = new BorrowingRecord(user, book, borrowDate, dueDate);
        BorrowingRecord savedRecord = borrowingRepository.save(borrowingRecord);

        return savedRecord;
    }

    public BorrowingRecord returnBook(Long borrowingId, Long userId) {
        BorrowingRecord borrowingRecord = borrowingRepository.findById(borrowingId)
                .orElseThrow(() -> new RuntimeException("Borrowing record not found with id: " + borrowingId));

        // Verify the user is the one returning the book
        if (!borrowingRecord.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized: User does not own this borrowing record");
        }

        // Check if already returned
        if (!borrowingRecord.isActive()) {
            throw new RuntimeException("Book has already been returned");
        }

        // Update borrowing record
        borrowingRecord.markAsReturned();
        BorrowingRecord savedRecord = borrowingRepository.save(borrowingRecord);

        return savedRecord;
    }

    public List<BorrowingRecord> getActiveBorrowingsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        return borrowingRepository.findActiveBorrowingsByUser(user);
    }

    public List<BorrowingRecord> getOverdueBorrowings() {
        return borrowingRepository.findOverdueBorrowings(LocalDateTime.now());
    }

    public List<BorrowingRecord> getAllBorrowings() {
        return borrowingRepository.findAll();
    }

    public List<BorrowingRecord> getBorrowingsByStatus(BorrowingRecord.BorrowingStatus status) {
        return borrowingRepository.findByStatus(status);
    }

    public Optional<BorrowingRecord> getBorrowingById(Long id) {
        return borrowingRepository.findById(id);
    }

    public List<BorrowingRecord> getBorrowingHistoryByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        return borrowingRepository.findBorrowingHistoryByUser(user);
    }

    public List<BorrowingRecord> getBorrowingHistoryByBook(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));

        return borrowingRepository.findBorrowingHistoryByBook(book);
    }

    public long getActiveBorrowingsCount() {
        return borrowingRepository.countActiveBorrowings();
    }

    public long getOverdueBorrowingsCount() {
        return borrowingRepository.countOverdueBorrowings();
    }

    public long getReturnedBorrowingsCount() {
        return borrowingRepository.countReturnedBorrowings();
    }

    public List<Object[]> getMostBorrowedBooks() {
        return borrowingRepository.findMostBorrowedBooks();
    }

    public List<Object[]> getMostActiveBorrowers() {
        return borrowingRepository.findMostActiveBorrowers();
    }

    public boolean canUserBorrowMoreBooks(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        long activeBorrowings = borrowingRepository.countActiveBorrowingsByUser(user);
        return activeBorrowings < MAX_BOOKS_PER_USER;
    }

    public long getUserActiveBorrowingsCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        return borrowingRepository.countActiveBorrowingsByUser(user);
    }

    public long getUserOverdueBorrowingsCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        return borrowingRepository.countOverdueBorrowingsByUser(user, LocalDateTime.now());
    }

    public void extendDueDate(Long borrowingId, Long userId, Integer additionalDays) {
        BorrowingRecord borrowingRecord = borrowingRepository.findById(borrowingId)
                .orElseThrow(() -> new RuntimeException("Borrowing record not found with id: " + borrowingId));

        // Verify the user owns this borrowing record
        if (!borrowingRecord.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized: User does not own this borrowing record");
        }

        // Check if already returned or overdue
        if (!borrowingRecord.isActive()) {
            throw new RuntimeException("Cannot extend due date for returned or overdue books");
        }

        // Extend due date
        LocalDateTime newDueDate = borrowingRecord.getDueDate().plusDays(additionalDays);
        borrowingRecord.setDueDate(newDueDate);
        borrowingRepository.save(borrowingRecord);
    }

    public void markAsLost(Long borrowingId, Long userId) {
        BorrowingRecord borrowingRecord = borrowingRepository.findById(borrowingId)
                .orElseThrow(() -> new RuntimeException("Borrowing record not found with id: " + borrowingId));

        // Only admin or staff can mark as lost
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        if (!user.canManageBooks()) {
            throw new RuntimeException("Unauthorized: Only admin or staff can mark books as lost");
        }

        borrowingRecord.setStatus(BorrowingRecord.BorrowingStatus.LOST);
        borrowingRepository.save(borrowingRecord);
    }

    public void markAsDamaged(Long borrowingId, Long userId) {
        BorrowingRecord borrowingRecord = borrowingRepository.findById(borrowingId)
                .orElseThrow(() -> new RuntimeException("Borrowing record not found with id: " + borrowingId));

        // Only admin or staff can mark as damaged
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        if (!user.canManageBooks()) {
            throw new RuntimeException("Unauthorized: Only admin or staff can mark books as damaged");
        }

        borrowingRecord.setStatus(BorrowingRecord.BorrowingStatus.DAMAGED);
        borrowingRepository.save(borrowingRecord);
    }

    @Transactional(readOnly = true)
    public List<Object[]> getBorrowingTrends(LocalDateTime startDate, LocalDateTime endDate) {
        return borrowingRepository.getBorrowingTrends(startDate, endDate);
    }

    @Transactional(readOnly = true)
    public List<Object[]> getOverdueAnalysis() {
        return borrowingRepository.getOverdueAnalysis();
    }

    @Transactional(readOnly = true)
    public Double getAverageBorrowingDuration() {
        return borrowingRepository.getAverageBorrowingDuration();
    }

    @Transactional(readOnly = true)
    public List<Object[]> getPeakBorrowingHours() {
        return borrowingRepository.getPeakBorrowingHours();
    }

    @Transactional(readOnly = true)
    public List<Object[]> getUsersWithOverdueBooks() {
        return borrowingRepository.getUsersWithOverdueBooks();
    }
}
