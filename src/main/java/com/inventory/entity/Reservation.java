package com.inventory.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {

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
    @NotNull(message = "Reservation date is required")
    @Column(name = "reservation_date", nullable = false)
    private LocalDateTime reservationDate;

    @Column(name = "expiration_date")
    private LocalDateTime expirationDate;

    @Column(name = "fulfilled_date")
    private LocalDateTime fulfilledDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReservationStatus status;

    @Column(name = "priority")
    private Integer priority = 1; // Lower number = higher priority

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public enum ReservationStatus {
        ACTIVE,      // Waiting for book to become available
        FULFILLED,   // Book has been borrowed by this user
        EXPIRED,     // Reservation expired without fulfillment
        CANCELLED    // User cancelled the reservation
    }

    // Constructors
    public Reservation() {}

    public Reservation(User user, Book book, Integer priority, LocalDateTime reservationDate, LocalDateTime expirationDate) {
        this.user = user;
        this.book = book;
        this.reservationDate = reservationDate;
        this.expirationDate = expirationDate;
        this.status = ReservationStatus.ACTIVE;
        this.priority = priority;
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

    public LocalDateTime getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(LocalDateTime reservationDate) {
        this.reservationDate = reservationDate;
    }

    public LocalDateTime getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDateTime expirationDate) {
        this.expirationDate = expirationDate;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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
        return status == ReservationStatus.ACTIVE;
    }

    public boolean isFulfilled() {
        return status == ReservationStatus.FULFILLED;
    }

    public boolean isExpired() {
        return status == ReservationStatus.EXPIRED ||
               (status == ReservationStatus.ACTIVE && LocalDateTime.now().isAfter(expirationDate));
    }

    public boolean isCancelled() {
        return status == ReservationStatus.CANCELLED;
    }

    public LocalDateTime getFulfilledDate() {
        return fulfilledDate;
    }

    public void setFulfilledDate(LocalDateTime fulfilledDate) {
        this.fulfilledDate = fulfilledDate;
    }

    public void fulfill() {
        this.status = ReservationStatus.FULFILLED;
    }

    public void expire() {
        if (this.status == ReservationStatus.ACTIVE) {
            this.status = ReservationStatus.EXPIRED;
        }
    }

    public void cancel() {
        if (this.status == ReservationStatus.ACTIVE) {
            this.status = ReservationStatus.CANCELLED;
        }
    }

    public boolean isExpiredOrCancelled() {
        return isExpired() || isCancelled();
    }

    public long getDaysUntilExpiration() {
        if (isExpiredOrCancelled()) {
            return 0;
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(expirationDate)) {
            return 0;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(now, expirationDate);
    }
}
