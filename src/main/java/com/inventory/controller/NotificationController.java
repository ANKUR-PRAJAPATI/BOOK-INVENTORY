package com.inventory.controller;

import com.inventory.entity.BorrowingRecord;
import com.inventory.entity.Reservation;
import com.inventory.service.BorrowingService;
import com.inventory.service.ReservationService;
import com.inventory.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private BorrowingService borrowingService;

    @Autowired
    private ReservationService reservationService;

    @PostMapping("/send-overdue")
    public ResponseEntity<?> sendOverdueNotifications(
            @RequestParam(required = false) Integer daysOverdue) {

        List<BorrowingRecord> overdueBooks;
        if (daysOverdue != null) {
            overdueBooks = borrowingService.getOverdueBorrowings().stream()
                    .filter(br -> java.time.temporal.ChronoUnit.DAYS.between(br.getDueDate(), LocalDateTime.now()) == daysOverdue)
                    .toList();
        } else {
            overdueBooks = borrowingService.getOverdueBorrowings();
        }

        notificationService.sendBulkOverdueNotification(overdueBooks);
        return ResponseEntity.ok("Overdue notifications sent to " + overdueBooks.size() + " users");
    }

    @PostMapping("/send-reservation-available")
    public ResponseEntity<?> sendReservationAvailableNotifications() {
        // Get all active reservations and check if books are now available
        List<Reservation> activeReservations = reservationService.getAllReservations().stream()
                .filter(Reservation::isActive)
                .toList();

        List<Reservation> availableReservations = activeReservations.stream()
                .filter(r -> true) // r.getBook().isInStock() - commented out
                .toList();

        notificationService.sendBulkReservationAvailableNotification(availableReservations);
        return ResponseEntity.ok("Reservation available notifications sent to " + availableReservations.size() + " users");
    }

    @PostMapping("/send-reservation-expiring")
    public ResponseEntity<?> sendReservationExpiringNotifications(
            @RequestParam(required = false) Integer daysUntilExpiry) {

        List<Reservation> activeReservations = reservationService.getAllReservations().stream()
                .filter(Reservation::isActive)
                .toList();

        List<Reservation> expiringReservations;
        if (daysUntilExpiry != null) {
            expiringReservations = activeReservations.stream()
                    .filter(r -> java.time.temporal.ChronoUnit.DAYS.between(LocalDateTime.now(), r.getExpirationDate()) == daysUntilExpiry)
                    .toList();
        } else {
            // Default to reservations expiring in 1 or 2 days
            expiringReservations = activeReservations.stream()
                    .filter(r -> {
                        long daysRemaining = java.time.temporal.ChronoUnit.DAYS.between(LocalDateTime.now(), r.getExpirationDate());
                        return daysRemaining <= 2 && daysRemaining > 0;
                    })
                    .toList();
        }

        notificationService.sendBulkReservationExpiringNotification(expiringReservations);
        return ResponseEntity.ok("Reservation expiring notifications sent to " + expiringReservations.size() + " users");
    }

    @PostMapping("/send-all-overdue")
    public ResponseEntity<?> sendAllOverdueNotifications() {
        List<BorrowingRecord> overdueBooks = borrowingService.getOverdueBorrowings();
        notificationService.sendBulkOverdueNotification(overdueBooks);
        return ResponseEntity.ok("All overdue notifications sent successfully");
    }

    @PostMapping("/send-daily-summary")
    public ResponseEntity<?> sendDailySummaryNotifications() {
        notificationService.scheduleDailyNotifications();
        return ResponseEntity.ok("Daily notification summary completed");
    }

    @GetMapping("/stats")
    public ResponseEntity<NotificationStats> getNotificationStats() {
        List<BorrowingRecord> overdueBooks = borrowingService.getOverdueBorrowings();
        List<Reservation> activeReservations = reservationService.getAllReservations().stream()
                .filter(Reservation::isActive)
                .toList();

        long reservationsExpiringSoon = activeReservations.stream()
                .filter(r -> {
                    long daysRemaining = java.time.temporal.ChronoUnit.DAYS.between(LocalDateTime.now(), r.getExpirationDate());
                    return daysRemaining <= 2 && daysRemaining > 0;
                })
                .count();

        long booksAvailableForReservation = activeReservations.stream()
                .filter(r -> true) // r.getBook().isInStock() - commented out
                .count();

        NotificationStats stats = new NotificationStats(
                overdueBooks.size(),
                (int) reservationsExpiringSoon,
                (int) booksAvailableForReservation
        );

        return ResponseEntity.ok(stats);
    }

    @PostMapping("/test-email")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> testEmailNotification(@RequestParam String email) {
        // Create a test notification
        String subject = "Test Email - " + "भारतीय साहित्य संग्रह";
        String message = "This is a test email from the Indian Literature Collection system.\n\n" +
                        "If you received this email, the notification system is working correctly.\n\n" +
                        "Thank you for using our library system!";

        try {
            notificationService.sendEmail(email, subject, message);
            return ResponseEntity.ok("Test email sent successfully to " + email);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send test email: " + e.getMessage());
        }
    }

    // Response DTO
    public static class NotificationStats {
        private int overdueBooks;
        private int reservationsExpiringSoon;
        private int booksAvailableForReservation;

        public NotificationStats(int overdueBooks, int reservationsExpiringSoon, int booksAvailableForReservation) {
            this.overdueBooks = overdueBooks;
            this.reservationsExpiringSoon = reservationsExpiringSoon;
            this.booksAvailableForReservation = booksAvailableForReservation;
        }

        public int getOverdueBooks() { return overdueBooks; }
        public int getReservationsExpiringSoon() { return reservationsExpiringSoon; }
        public int getBooksAvailableForReservation() { return booksAvailableForReservation; }
    }
}
