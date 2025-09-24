package com.inventory.controller;

import com.inventory.entity.Reservation;
import com.inventory.entity.User;
import com.inventory.service.ReservationService;
import com.inventory.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private UserService userService;

    @PostMapping("/reserve")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or hasRole('VIEWER')")
    public ResponseEntity<Reservation> reserveBook(
            @RequestParam Long bookId,
            Authentication authentication) {

        User currentUser = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Reservation reservation = reservationService.createReservation(currentUser.getId(), bookId);
        return ResponseEntity.ok(reservation);
    }

    @PostMapping("/{reservationId}/cancel")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or hasRole('VIEWER')")
    public ResponseEntity<Reservation> cancelReservation(
            @PathVariable Long reservationId,
            Authentication authentication) {

        User currentUser = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Reservation reservation = reservationService.cancelReservation(reservationId, currentUser.getId());
        return ResponseEntity.ok(reservation);
    }

    @PostMapping("/{reservationId}/fulfill")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<Reservation> fulfillReservation(
            @PathVariable Long reservationId,
            Authentication authentication) {

        User currentUser = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Reservation reservation = reservationService.fulfillReservation(reservationId, currentUser.getId());
        return ResponseEntity.ok(reservation);
    }

    @PostMapping("/{reservationId}/extend")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or hasRole('VIEWER')")
    public ResponseEntity<Reservation> extendReservation(
            @PathVariable Long reservationId,
            @RequestParam Integer additionalDays,
            Authentication authentication) {

        User currentUser = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Reservation reservation = reservationService.extendReservation(reservationId, currentUser.getId(), additionalDays);
        return ResponseEntity.ok(reservation);
    }

    @GetMapping("/my-reservations")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or hasRole('VIEWER')")
    public ResponseEntity<List<Reservation>> getMyActiveReservations(Authentication authentication) {
        User currentUser = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Reservation> reservations = reservationService.getActiveReservationsByUser(currentUser.getId());
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/history")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or hasRole('VIEWER')")
    public ResponseEntity<List<Reservation>> getMyReservationHistory(Authentication authentication) {
        User currentUser = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Reservation> history = reservationService.getReservationHistoryByUser(currentUser.getId());
        return ResponseEntity.ok(history);
    }

    @GetMapping("/book/{bookId}/queue")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<Reservation>> getBookReservationQueue(@PathVariable Long bookId) {
        List<Reservation> queue = reservationService.getActiveReservationsByBook(bookId);
        return ResponseEntity.ok(queue);
    }

    @GetMapping("/book/{bookId}/history")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<Reservation>> getBookReservationHistory(@PathVariable Long bookId) {
        List<Reservation> history = reservationService.getReservationHistoryByBook(bookId);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/book/{bookId}/next-in-queue")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<Reservation>> getNextInQueueForBook(@PathVariable Long bookId) {
        List<Reservation> nextInQueue = reservationService.getNextInQueueForBook(bookId);
        return ResponseEntity.ok(nextInQueue);
    }

    @GetMapping("/book/{bookId}/queue-position")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or hasRole('VIEWER')")
    public ResponseEntity<QueuePosition> getQueuePosition(
            @PathVariable Long bookId,
            Authentication authentication) {

        User currentUser = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        long position = reservationService.getQueuePosition(bookId, currentUser.getId());
        long totalInQueue = reservationService.getBookActiveReservationsCount(bookId);

        return ResponseEntity.ok(new QueuePosition(position, totalInQueue));
    }

    @GetMapping("/expired")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<Reservation>> getExpiredReservations() {
        List<Reservation> expiredReservations = reservationService.getExpiredReservations();
        return ResponseEntity.ok(expiredReservations);
    }

    @PostMapping("/expire")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<?> expireReservations() {
        reservationService.expireReservations();
        return ResponseEntity.ok("Expired reservations processed successfully");
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<ReservationStats> getReservationStats() {
        long activeReservations = reservationService.getActiveReservationsCount();
        long fulfilledReservations = reservationService.getFulfilledReservationsCount();
        long expiredReservations = reservationService.getExpiredReservationsCount();
        long cancelledReservations = reservationService.getCancelledReservationsCount();

        return ResponseEntity.ok(new ReservationStats(activeReservations, fulfilledReservations,
                expiredReservations, cancelledReservations));
    }

    @GetMapping("/user/{userId}/active")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<Reservation>> getUserActiveReservations(@PathVariable Long userId) {
        List<Reservation> reservations = reservationService.getActiveReservationsByUser(userId);
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/user/{userId}/history")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<Reservation>> getUserReservationHistory(@PathVariable Long userId) {
        List<Reservation> history = reservationService.getReservationHistoryByUser(userId);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/reports/most-reserved")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<Object[]>> getMostReservedBooks() {
        List<Object[]> mostReserved = reservationService.getMostReservedBooks();
        return ResponseEntity.ok(mostReserved);
    }

    @GetMapping("/reports/most-active-reservers")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<Object[]>> getMostActiveReservers() {
        List<Object[]> mostActive = reservationService.getMostActiveReservers();
        return ResponseEntity.ok(mostActive);
    }

    // Inner classes for response DTOs
    public static class QueuePosition {
        private long position;
        private long totalInQueue;

        public QueuePosition(long position, long totalInQueue) {
            this.position = position;
            this.totalInQueue = totalInQueue;
        }

        public long getPosition() { return position; }
        public long getTotalInQueue() { return totalInQueue; }
    }

    public static class ReservationStats {
        private long activeReservations;
        private long fulfilledReservations;
        private long expiredReservations;
        private long cancelledReservations;

        public ReservationStats(long activeReservations, long fulfilledReservations,
                              long expiredReservations, long cancelledReservations) {
            this.activeReservations = activeReservations;
            this.fulfilledReservations = fulfilledReservations;
            this.expiredReservations = expiredReservations;
            this.cancelledReservations = cancelledReservations;
        }

        public long getActiveReservations() { return activeReservations; }
        public long getFulfilledReservations() { return fulfilledReservations; }
        public long getExpiredReservations() { return expiredReservations; }
        public long getCancelledReservations() { return cancelledReservations; }
        public long getTotalReservations() {
            return activeReservations + fulfilledReservations + expiredReservations + cancelledReservations;
        }
    }
}
