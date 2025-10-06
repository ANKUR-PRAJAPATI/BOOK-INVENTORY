package com.inventory.service;

import com.inventory.entity.BorrowingRecord;
import com.inventory.entity.Reservation;
import com.inventory.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private JavaMailSender mailSender;

    private static final String LIBRARY_EMAIL = "library@indianliterature.com";
    private static final String LIBRARY_NAME = "भारतीय साहित्य संग्रह";

    public void sendOverdueNotification(BorrowingRecord borrowingRecord) {
        User user = borrowingRecord.getUser();
        String subject = "Overdue Book Notice - " + LIBRARY_NAME;

        String message = String.format(
            "Dear %s %s,\n\n" +
            "This is a friendly reminder that you have an overdue book:\n\n" +
            "Book: %s by %s\n" +
            "ISBN: %s\n" +
            "Borrowed Date: %s\n" +
            "Due Date: %s\n" +
            "Days Overdue: %d\n\n" +
            "Please return the book as soon as possible to avoid any late fees.\n\n" +
            "You can return the book at our library or contact us for assistance.\n\n" +
            "Thank you for using %s!\n\n" +
            "Best regards,\n" +
            "%s Team",
            user.getFirstName(),
            user.getLastName(),
            borrowingRecord.getBook().getTitle(),
            borrowingRecord.getBook().getAuthor(),
            borrowingRecord.getBook().getIsbn(),
            borrowingRecord.getBorrowDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            borrowingRecord.getDueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            java.time.temporal.ChronoUnit.DAYS.between(borrowingRecord.getDueDate(), LocalDateTime.now()),
            LIBRARY_NAME,
            LIBRARY_NAME
        );

        sendEmail(user.getEmail(), subject, message);
    }

    public void sendReservationAvailableNotification(Reservation reservation) {
        User user = reservation.getUser();
        String subject = "Book Now Available - " + LIBRARY_NAME;

        String message = String.format(
            "Dear %s %s,\n\n" +
            "Great news! The book you reserved is now available:\n\n" +
            "Book: %s by %s\n" +
            "ISBN: %s\n" +
            "Reserved Date: %s\n" +
            "Reservation Expires: %s\n\n" +
            "Please visit the library within 2 days to borrow the book, " +
            "otherwise it may be given to the next person in the queue.\n\n" +
            "Thank you for using %s!\n\n" +
            "Best regards,\n" +
            "%s Team",
            user.getFirstName(),
            user.getLastName(),
            reservation.getBook().getTitle(),
            reservation.getBook().getAuthor(),
            reservation.getBook().getIsbn(),
            reservation.getReservationDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            reservation.getExpirationDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            LIBRARY_NAME,
            LIBRARY_NAME
        );

        sendEmail(user.getEmail(), subject, message);
    }

    public void sendReservationExpiringNotification(Reservation reservation) {
        User user = reservation.getUser();
        String subject = "Reservation Expiring Soon - " + LIBRARY_NAME;

        String message = String.format(
            "Dear %s %s,\n\n" +
            "This is a reminder that your reservation for the following book will expire soon:\n\n" +
            "Book: %s by %s\n" +
            "ISBN: %s\n" +
            "Reserved Date: %s\n" +
            "Expires: %s\n" +
            "Days Remaining: %d\n\n" +
            "Please visit the library soon to borrow the book before it expires.\n\n" +
            "Thank you for using %s!\n\n" +
            "Best regards,\n" +
            "%s Team",
            user.getFirstName(),
            user.getLastName(),
            reservation.getBook().getTitle(),
            reservation.getBook().getAuthor(),
            reservation.getBook().getIsbn(),
            reservation.getReservationDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            reservation.getExpirationDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            java.time.temporal.ChronoUnit.DAYS.between(LocalDateTime.now(), reservation.getExpirationDate()),
            LIBRARY_NAME,
            LIBRARY_NAME
        );

        sendEmail(user.getEmail(), subject, message);
    }

    public void sendWelcomeNotification(User user) {
        String subject = "Welcome to " + LIBRARY_NAME;

        String message = String.format(
            "Dear %s %s,\n\n" +
            "Welcome to %s!\n\n" +
            "Your account has been successfully created with the following details:\n\n" +
            "Username: %s\n" +
            "Email: %s\n" +
            "Role: %s\n\n" +
            "You can now:\n" +
            "• Browse our collection of Indian literature\n" +
            "• Borrow books (up to 5 at a time)\n" +
            "• Reserve books that are currently unavailable\n" +
            "• Track your borrowing history\n\n" +
            "Visit our library or access our online catalog to get started.\n\n" +
            "Thank you for joining %s!\n\n" +
            "Best regards,\n" +
            "%s Team",
            user.getFirstName(),
            user.getLastName(),
            LIBRARY_NAME,
            user.getUsername(),
            user.getEmail(),
            user.getRole().name(),
            LIBRARY_NAME,
            LIBRARY_NAME
        );

        sendEmail(user.getEmail(), subject, message);
    }

    public void sendBookReturnedNotification(BorrowingRecord borrowingRecord) {
        User user = borrowingRecord.getUser();
        String subject = "Book Returned Successfully - " + LIBRARY_NAME;

        String message = String.format(
            "Dear %s %s,\n\n" +
            "Thank you for returning the following book:\n\n" +
            "Book: %s by %s\n" +
            "ISBN: %s\n" +
            "Returned Date: %s\n\n" +
            "Your account is now clear and you can borrow more books.\n\n" +
            "We hope you enjoyed reading this book!\n\n" +
            "Thank you for using %s!\n\n" +
            "Best regards,\n" +
            "%s Team",
            user.getFirstName(),
            user.getLastName(),
            borrowingRecord.getBook().getTitle(),
            borrowingRecord.getBook().getAuthor(),
            borrowingRecord.getBook().getIsbn(),
            borrowingRecord.getReturnDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            LIBRARY_NAME,
            LIBRARY_NAME
        );

        sendEmail(user.getEmail(), subject, message);
    }

    public void sendReservationFulfilledNotification(Reservation reservation) {
        User user = reservation.getUser();
        String subject = "Reservation Fulfilled - " + LIBRARY_NAME;

        String message = String.format(
            "Dear %s %s,\n\n" +
            "Your reservation has been fulfilled! You can now borrow the following book:\n\n" +
            "Book: %s by %s\n" +
            "ISBN: %s\n" +
            "Fulfilled Date: %s\n\n" +
            "Please visit the library within 2 days to pick up your book.\n\n" +
            "Thank you for using %s!\n\n" +
            "Best regards,\n" +
            "%s Team",
            user.getFirstName(),
            user.getLastName(),
            reservation.getBook().getTitle(),
            reservation.getBook().getAuthor(),
            reservation.getBook().getIsbn(),
            reservation.getFulfilledDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            LIBRARY_NAME,
            LIBRARY_NAME
        );

        sendEmail(user.getEmail(), subject, message);
    }

    public void sendBulkOverdueNotification(List<BorrowingRecord> overdueBooks) {
        for (BorrowingRecord borrowingRecord : overdueBooks) {
            try {
                sendOverdueNotification(borrowingRecord);
                Thread.sleep(1000); // Rate limiting to avoid spam filters
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void sendBulkReservationExpiringNotification(List<Reservation> expiringReservations) {
        for (Reservation reservation : expiringReservations) {
            try {
                sendReservationExpiringNotification(reservation);
                Thread.sleep(1000); // Rate limiting to avoid spam filters
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void sendBulkReservationAvailableNotification(List<Reservation> availableReservations) {
        for (Reservation reservation : availableReservations) {
            try {
                sendReservationAvailableNotification(reservation);
                Thread.sleep(1000); // Rate limiting to avoid spam filters
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void sendEmail(String to, String subject, String message) {
        try {
            SimpleMailMessage email = new SimpleMailMessage();
            email.setFrom(LIBRARY_EMAIL);
            email.setTo(to);
            email.setSubject(subject);
            email.setText(message);

            mailSender.send(email);
        } catch (Exception e) {
            // Log error but don't throw exception to avoid breaking the main flow
            System.err.println("Failed to send email to " + to + ": " + e.getMessage());
        }
    }

    public void scheduleDailyNotifications() {
        // This method would be called by a scheduler to send daily notifications
        // Implementation would depend on the scheduling framework used (e.g., @Scheduled in Spring)

        LocalDateTime now = LocalDateTime.now();

        // Send overdue notifications for books overdue by 1, 3, 7, 14, 30 days
        // Send reservation expiring notifications for reservations expiring in 1, 2 days
        // Send reservation available notifications for books that became available

        System.out.println("Daily notification check completed at " + now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }
}
