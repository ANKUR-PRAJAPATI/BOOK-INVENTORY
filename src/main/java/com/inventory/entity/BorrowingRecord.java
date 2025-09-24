package com.inventory.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "borrowing_records")
public class BorrowingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull(message = "Book is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @NotNull(message = "Borrow date is required")
    @Column(name = "borrow_date", nullable = false)
    private LocalDateTime borrowDate;

    @Column(name = "due_date", nullable = false)
    private LocalDateTime dueDate;

    @Column(name = "return_date")
    private LocalDateTime returnDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BorrowingStatus status;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "fine_amount")
    private Double fineAmount = 0.0;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public enum BorrowingStatus {
        ACTIVE,      // Currently borrowed
        RETURNED,    // Returned on time
        OVERDUE,     // Past due date
        LOST,        // Book reported lost
        DAMAGED      // Book returned damaged
    }

    // Constructors
    public BorrowingRecord() {}

    public BorrowingRecord(User user, Book book, LocalDateTime borrowDate, LocalDateTime dueDate) {
        this.user = user;
        this.book = book;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.status = BorrowingStatus.ACTIVE;
        this.fineAmount = 0.0;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public LocalDateTime getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDateTime borrowDate) {
        this.borrowDate = borrowDate;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }

    public BorrowingStatus getStatus() {
        return status;
    }

    public void setStatus(BorrowingStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Double getFineAmount() {
        return fineAmount;
    }

    public void setFineAmount(Double fineAmount) {
        this.fineAmount = fineAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Helper methods
    public boolean isActive() {
        return status == BorrowingStatus.ACTIVE;
    }

    public boolean isReturned() {
        return status == BorrowingStatus.RETURNED;
    }

    public boolean isOverdue() {
        return status == BorrowingStatus.OVERDUE ||
               (status == BorrowingStatus.ACTIVE && LocalDateTime.now().isAfter(dueDate));
    }

    public boolean isLost() {
        return status == BorrowingStatus.LOST;
    }

    public boolean isDamaged() {
        return status == BorrowingStatus.DAMAGED;
    }

    public void markAsReturned() {
        this.status = BorrowingStatus.RETURNED;
        this.returnDate = LocalDateTime.now();
    }

    public void markAsOverdue() {
        if (this.status == BorrowingStatus.ACTIVE && LocalDateTime.now().isAfter(dueDate)) {
            this.status = BorrowingStatus.OVERDUE;
        }
    }

    public long getDaysOverdue() {
        if (!isOverdue()) {
            return 0;
        }
        LocalDateTime now = LocalDateTime.now();
        return java.time.temporal.ChronoUnit.DAYS.between(dueDate, now);
    }

    public void calculateFine(double dailyFineRate) {
        if (isOverdue()) {
            long daysOverdue = getDaysOverdue();
            this.fineAmount = daysOverdue * dailyFineRate;
        }
    }
}
