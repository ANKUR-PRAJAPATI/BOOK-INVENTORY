package com.inventory.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Author is required")
    @Column(nullable = false)
    private String author;

    @NotBlank(message = "ISBN is required")
    @Column(unique = true, nullable = false)
    private String isbn;

    private String publisher;

    @NotNull(message = "Publication year is required")
    private Integer publicationYear;

    private String genre;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    private Integer quantity;

    @Positive(message = "Price must be positive")
    private Double price;

    private String description;

    // Commented out relationships to fix startup issue
    // @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    // private Set<BorrowingRecord> borrowingRecords = new HashSet<>();

    // @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    // private Set<Reservation> reservations = new HashSet<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Constructors
    public Book() {}

    public Book(String title, String author, String isbn, String publisher,
                Integer publicationYear, String genre, Integer quantity, Double price, String description) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publisher = publisher;
        this.publicationYear = publicationYear;
        this.genre = genre;
        this.quantity = quantity;
        this.price = price;
        this.description = description;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // Commented out getters and setters for relationships
    // public Set<BorrowingRecord> getBorrowingRecords() {
    //     return borrowingRecords;
    // }

    // public void setBorrowingRecords(Set<BorrowingRecord> borrowingRecords) {
    //     this.borrowingRecords = borrowingRecords;
    // }

    // public Set<Reservation> getReservations() {
    //     return reservations;
    // }

    // public void setReservations(Set<Reservation> reservations) {
    //     this.reservations = reservations;
    // }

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

    // Commented out helper methods that use relationships
    // public Integer getAvailableQuantity() {
    //     // Calculate available quantity based on active borrowings
    //     long borrowedCount = borrowingRecords.stream()
    //             .filter(BorrowingRecord::isActive)
    //             .count();
    //     return Math.max(0, quantity - (int) borrowedCount);
    // }

    // public boolean isInStock() {
    //     return getAvailableQuantity() > 0;
    // }

    // public boolean isLowStock(int threshold) {
    //     return getAvailableQuantity() <= threshold && getAvailableQuantity() > 0;
    // }

    // public boolean isOutOfStock() {
    //     return getAvailableQuantity() == 0;
    // }

    // public boolean hasActiveReservations() {
    //     return reservations.stream().anyMatch(Reservation::isActive);
    // }

    // public long getActiveReservationCount() {
    //     return reservations.stream()
    //             .filter(Reservation::isActive)
    //             .count();
    // }

    // public boolean isReserved() {
    //     return getActiveReservationCount() > 0;
    // }

    // public boolean canBeReserved() {
    //     return isOutOfStock() && !hasActiveReservations();
    // }

    // public boolean hasReservationsByUser(User user) {
    //     return reservations.stream()
    //             .anyMatch(r -> r.getUser().getId().equals(user.getId()) && r.isActive());
    // }

    // public Integer getNextReservationPriority() {
    //     if (reservations.isEmpty()) {
    //         return 1;
    //     }

    //     return reservations.stream()
    //             .filter(Reservation::isActive)
    //             .mapToInt(Reservation::getPriority)
    //             .min()
    //             .orElse(1);
    // }

    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", isbn='" + isbn + '\'' +
                ", publisher='" + publisher + '\'' +
                ", publicationYear=" + publicationYear +
                ", genre='" + genre + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", description='" + description + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
