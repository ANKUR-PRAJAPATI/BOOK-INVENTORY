package com.inventory.service;

import com.inventory.entity.Reservation;
import com.inventory.entity.User;
import com.inventory.entity.Book;
import com.inventory.repository.ReservationRepository;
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
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    private static final int DEFAULT_RESERVATION_DAYS = 7; // 1 week
    private static final int MAX_RESERVATIONS_PER_USER = 3;
    private static final int HIGH_PRIORITY_THRESHOLD = 2; // Books with <= 2 copies get higher priority

    public Reservation createReservation(Long userId, Long bookId) {
        // Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        // Validate book
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));

        // Check if user can make more reservations
        long activeReservations = reservationRepository.countActiveReservationsByUser(user);
        if (activeReservations >= MAX_RESERVATIONS_PER_USER) {
            throw new RuntimeException("User has reached maximum reservation limit of " + MAX_RESERVATIONS_PER_USER + " books");
        }

        // Check if book is available for borrowing (if available, user should borrow, not reserve)
        // if (book.isInStock()) {
        //     throw new RuntimeException("Book is currently available for borrowing. Please borrow instead of reserving.");
        // }

        // Check if user already has a reservation for this book
        Optional<Reservation> existingReservation =
                reservationRepository.findActiveReservationByUserAndBook(user, book);
        if (existingReservation.isPresent()) {
            throw new RuntimeException("User already has an active reservation for this book");
        }

        // Determine priority based on book availability and user role
        int priority = calculateReservationPriority(book, user);

        // Calculate expiration date
        LocalDateTime reservationDate = LocalDateTime.now();
        LocalDateTime expirationDate = reservationDate.plusDays(DEFAULT_RESERVATION_DAYS);

        // Create reservation
        Reservation reservation = new Reservation(user, book, priority, reservationDate, expirationDate);
        Reservation savedReservation = reservationRepository.save(reservation);

        return savedReservation;
    }

    public Reservation cancelReservation(Long reservationId, Long userId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + reservationId));

        // Verify the user owns this reservation or is admin/staff
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        if (!reservation.getUser().getId().equals(userId) && !user.canManageBooks()) {
            throw new RuntimeException("Unauthorized: User does not own this reservation");
        }

        // Check if reservation is still active
        if (!reservation.isActive()) {
            throw new RuntimeException("Reservation is not active");
        }

        // Cancel reservation
        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        Reservation savedReservation = reservationRepository.save(reservation);

        return savedReservation;
    }

    public Reservation fulfillReservation(Long reservationId, Long userId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + reservationId));

        // Only admin or staff can fulfill reservations
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        if (!user.canManageBooks()) {
            throw new RuntimeException("Unauthorized: Only admin or staff can fulfill reservations");
        }

        // Check if reservation is active
        if (!reservation.isActive()) {
            throw new RuntimeException("Reservation is not active");
        }

        // Fulfill reservation
        reservation.setStatus(Reservation.ReservationStatus.FULFILLED);
        reservation.setFulfilledDate(LocalDateTime.now());
        Reservation savedReservation = reservationRepository.save(reservation);

        return savedReservation;
    }

    public List<Reservation> getActiveReservationsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        return reservationRepository.findActiveReservationsByUser(user);
    }

    public List<Reservation> getActiveReservationsByBook(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));

        return reservationRepository.findActiveReservationsByBook(book);
    }

    public List<Reservation> getExpiredReservations() {
        return reservationRepository.findExpiredReservations(LocalDateTime.now());
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public List<Reservation> getReservationsByStatus(Reservation.ReservationStatus status) {
        return reservationRepository.findByStatus(status);
    }

    public Optional<Reservation> getReservationById(Long id) {
        return reservationRepository.findById(id);
    }

    public List<Reservation> getReservationHistoryByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        return reservationRepository.findReservationHistoryByUser(user);
    }

    public List<Reservation> getReservationHistoryByBook(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));

        return reservationRepository.findReservationHistoryByBook(book);
    }

    public long getActiveReservationsCount() {
        return reservationRepository.countActiveReservations();
    }

    public long getFulfilledReservationsCount() {
        return reservationRepository.countFulfilledReservations();
    }

    public long getExpiredReservationsCount() {
        return reservationRepository.countExpiredReservations();
    }

    public long getCancelledReservationsCount() {
        return reservationRepository.countCancelledReservations();
    }

    public List<Object[]> getMostReservedBooks() {
        return reservationRepository.findMostReservedBooks();
    }

    public List<Object[]> getMostActiveReservers() {
        return reservationRepository.findMostActiveReservers();
    }

    public boolean canUserMakeReservation(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        long activeReservations = reservationRepository.countActiveReservationsByUser(user);
        return activeReservations < MAX_RESERVATIONS_PER_USER;
    }

    public long getUserActiveReservationsCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        return reservationRepository.countActiveReservationsByUser(user);
    }

    public long getBookActiveReservationsCount(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));

        return reservationRepository.countActiveReservationsByBook(book);
    }

    public List<Reservation> getNextInQueueForBook(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));

        return reservationRepository.findNextInQueueForBook(book);
    }

    public long getQueuePosition(Long bookId, Long userId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        Optional<Reservation> userReservation = reservationRepository.findActiveReservationByUserAndBook(user, book);
        if (userReservation.isEmpty()) {
            throw new RuntimeException("User does not have an active reservation for this book");
        }

        Reservation reservation = userReservation.get();
        return reservationRepository.getQueuePosition(book, reservation.getPriority(), reservation.getReservationDate());
    }

    public void expireReservations() {
        List<Reservation> expiredReservations = getExpiredReservations();
        for (Reservation reservation : expiredReservations) {
            reservation.setStatus(Reservation.ReservationStatus.EXPIRED);
            reservationRepository.save(reservation);
        }
    }

    private int calculateReservationPriority(Book book, User user) {
        int basePriority = 1; // Normal priority

        // Higher priority for books with fewer copies
        if (book.getQuantity() <= HIGH_PRIORITY_THRESHOLD) {
            basePriority = 0; // High priority
        }

        // Higher priority for admin and staff
        if (user.getRole() == User.UserRole.ADMIN || user.getRole() == User.UserRole.STAFF) {
            basePriority = Math.max(0, basePriority - 1);
        }

        return basePriority;
    }

    public Reservation extendReservation(Long reservationId, Long userId, Integer additionalDays) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + reservationId));

        // Verify the user owns this reservation
        if (!reservation.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized: User does not own this reservation");
        }

        // Check if reservation is still active
        if (!reservation.isActive()) {
            throw new RuntimeException("Cannot extend inactive reservation");
        }

        // Extend expiration date
        LocalDateTime newExpirationDate = reservation.getExpirationDate().plusDays(additionalDays);
        reservation.setExpirationDate(newExpirationDate);
        Reservation savedReservation = reservationRepository.save(reservation);

        return savedReservation;
    }

    @Transactional(readOnly = true)
    public List<Object[]> getReservationTrends(LocalDateTime startDate, LocalDateTime endDate) {
        return reservationRepository.getReservationTrends(startDate, endDate);
    }

    @Transactional(readOnly = true)
    public Double getFulfillmentRate() {
        return reservationRepository.getFulfillmentRate();
    }

    @Transactional(readOnly = true)
    public Double getAverageWaitingTime() {
        return reservationRepository.getAverageWaitingTime();
    }

    @Transactional(readOnly = true)
    public List<Object[]> getExpiryAnalysis() {
        return reservationRepository.getExpiryAnalysis();
    }
}
