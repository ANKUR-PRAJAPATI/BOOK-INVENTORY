package com.inventory.repository;

import com.inventory.entity.Reservation;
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
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Find active reservations for a user
    @Query("SELECT r FROM Reservation r WHERE r.user = :user AND r.status = 'ACTIVE'")
    List<Reservation> findActiveReservationsByUser(@Param("user") User user);

    // Find active reservations for a book
    @Query("SELECT r FROM Reservation r WHERE r.book = :book AND r.status = 'ACTIVE' ORDER BY r.priority ASC, r.reservationDate ASC")
    List<Reservation> findActiveReservationsByBook(@Param("book") Book book);

    // Find expired reservations
    @Query("SELECT r FROM Reservation r WHERE r.status = 'ACTIVE' AND r.expirationDate < :currentDate")
    List<Reservation> findExpiredReservations(@Param("currentDate") LocalDateTime currentDate);

    // Find reservations by status
    List<Reservation> findByStatus(Reservation.ReservationStatus status);

    // Find reservations by user
    List<Reservation> findByUser(User user);

    // Find reservations by book
    List<Reservation> findByBook(Book book);

    // Check if user already has a reservation for a book
    @Query("SELECT r FROM Reservation r WHERE r.user = :user AND r.book = :book AND r.status = 'ACTIVE'")
    Optional<Reservation> findActiveReservationByUserAndBook(@Param("user") User user, @Param("book") Book book);

    // Count active reservations for a user
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.user = :user AND r.status = 'ACTIVE'")
    long countActiveReservationsByUser(@Param("user") User user);

    // Count active reservations for a book
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.book = :book AND r.status = 'ACTIVE'")
    long countActiveReservationsByBook(@Param("book") Book book);

    // Get reservation queue position for a user and book
    @Query("SELECT COUNT(r) + 1 FROM Reservation r WHERE r.book = :book AND r.status = 'ACTIVE' AND " +
           "(r.priority < :priority OR (r.priority = :priority AND r.reservationDate < :reservationDate))")
    long getQueuePosition(@Param("book") Book book, @Param("priority") Integer priority,
                         @Param("reservationDate") LocalDateTime reservationDate);

    // Find reservations ready for fulfillment (book available and user is next in queue)
    @Query("SELECT r FROM Reservation r WHERE r.book = :book AND r.status = 'ACTIVE' " +
           "ORDER BY r.priority ASC, r.reservationDate ASC")
    List<Reservation> findReservationsForBookOrderByQueue(@Param("book") Book book);

    // Get reservation history for a user
    @Query("SELECT r FROM Reservation r WHERE r.user = :user ORDER BY r.reservationDate DESC")
    List<Reservation> findReservationHistoryByUser(@Param("user") User user);

    // Get reservation history for a book
    @Query("SELECT r FROM Reservation r WHERE r.book = :book ORDER BY r.reservationDate DESC")
    List<Reservation> findReservationHistoryByBook(@Param("book") Book book);

    // Find reservations within date range
    @Query("SELECT r FROM Reservation r WHERE r.reservationDate BETWEEN :startDate AND :endDate")
    List<Reservation> findReservationsInDateRange(@Param("startDate") LocalDateTime startDate,
                                                 @Param("endDate") LocalDateTime endDate);

    // Get statistics
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.status = 'ACTIVE'")
    long countActiveReservations();

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.status = 'FULFILLED'")
    long countFulfilledReservations();

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.status = 'EXPIRED'")
    long countExpiredReservations();

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.status = 'CANCELLED'")
    long countCancelledReservations();

    // Find most reserved books
    @Query("SELECT r.book, COUNT(r) as reservationCount FROM Reservation r " +
           "WHERE r.status IN ('ACTIVE', 'FULFILLED') " +
           "GROUP BY r.book ORDER BY reservationCount DESC")
    List<Object[]> findMostReservedBooks();

    // Find users with most reservations
    @Query("SELECT r.user, COUNT(r) as reservationCount FROM Reservation r " +
           "WHERE r.status IN ('ACTIVE', 'FULFILLED') " +
           "GROUP BY r.user ORDER BY reservationCount DESC")
    List<Object[]> findMostActiveReservers();

    // Find next reservation in queue for a book
    @Query("SELECT r FROM Reservation r WHERE r.book = :book AND r.status = 'ACTIVE' " +
           "ORDER BY r.priority ASC, r.reservationDate ASC")
    List<Reservation> findNextInQueueForBook(@Param("book") Book book);

    @Query("SELECT DATE(r.reservationDate) as reservationDate, COUNT(r) FROM Reservation r " +
           "WHERE r.reservationDate BETWEEN :startDate AND :endDate GROUP BY DATE(r.reservationDate) " +
           "ORDER BY reservationDate ASC")
    List<Object[]> getReservationTrends(@Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate);

    @Query("SELECT (COUNT(CASE WHEN r.status = 'FULFILLED' THEN 1 END) * 100.0) / COUNT(r) " +
           "FROM Reservation r WHERE r.status IN ('FULFILLED', 'EXPIRED', 'CANCELLED')")
    Double getFulfillmentRate();

    @Query("SELECT AVG(DATEDIFF('DAY', r.reservationDate, r.fulfilledDate)) FROM Reservation r " +
           "WHERE r.fulfilledDate IS NOT NULL AND r.status = 'FULFILLED'")
    Double getAverageWaitingTime();

    @Query("SELECT " +
           "CASE " +
           "WHEN DATEDIFF('DAY', r.reservationDate, r.expirationDate) <= 7 THEN '1-7 days' " +
           "WHEN DATEDIFF('DAY', r.reservationDate, r.expirationDate) <= 14 THEN '8-14 days' " +
           "ELSE '15+ days' END as durationCategory, " +
           "COUNT(r) " +
           "FROM Reservation r WHERE r.status = 'EXPIRED' " +
           "GROUP BY " +
           "CASE " +
           "WHEN DATEDIFF('DAY', r.reservationDate, r.expirationDate) <= 7 THEN '1-7 days' " +
           "WHEN DATEDIFF('DAY', r.reservationDate, r.expirationDate) <= 14 THEN '8-14 days' " +
           "ELSE '15+ days' END")
    List<Object[]> getExpiryAnalysis();
}
