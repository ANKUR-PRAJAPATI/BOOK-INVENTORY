package com.inventory.controller;

import com.inventory.entity.BorrowingRecord;
import com.inventory.entity.User;
import com.inventory.service.BorrowingService;
import com.inventory.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/borrowings")
public class BorrowingController {

    @Autowired
    private BorrowingService borrowingService;

    @Autowired
    private UserService userService;

    @PostMapping("/borrow")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or hasRole('VIEWER')")
    public ResponseEntity<BorrowingRecord> borrowBook(
            @RequestParam Long bookId,
            @RequestParam(required = false) Integer days,
            Authentication authentication) {

        User currentUser = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        BorrowingRecord borrowingRecord = borrowingService.borrowBook(currentUser.getId(), bookId, days);
        return ResponseEntity.ok(borrowingRecord);
    }

    @PostMapping("/{borrowingId}/return")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or hasRole('VIEWER')")
    public ResponseEntity<BorrowingRecord> returnBook(
            @PathVariable Long borrowingId,
            Authentication authentication) {

        User currentUser = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        BorrowingRecord borrowingRecord = borrowingService.returnBook(borrowingId, currentUser.getId());
        return ResponseEntity.ok(borrowingRecord);
    }

    @GetMapping("/my-books")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or hasRole('VIEWER')")
    public ResponseEntity<List<BorrowingRecord>> getMyActiveBorrowings(Authentication authentication) {
        User currentUser = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<BorrowingRecord> borrowings = borrowingService.getActiveBorrowingsByUser(currentUser.getId());
        return ResponseEntity.ok(borrowings);
    }

    @GetMapping("/history")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or hasRole('VIEWER')")
    public ResponseEntity<List<BorrowingRecord>> getMyBorrowingHistory(Authentication authentication) {
        User currentUser = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<BorrowingRecord> history = borrowingService.getBorrowingHistoryByUser(currentUser.getId());
        return ResponseEntity.ok(history);
    }

    @GetMapping("/book/{bookId}/history")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<BorrowingRecord>> getBookBorrowingHistory(@PathVariable Long bookId) {
        List<BorrowingRecord> history = borrowingService.getBorrowingHistoryByBook(bookId);
        return ResponseEntity.ok(history);
    }

    @PostMapping("/{borrowingId}/extend")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or hasRole('VIEWER')")
    public ResponseEntity<?> extendDueDate(
            @PathVariable Long borrowingId,
            @RequestParam Integer additionalDays,
            Authentication authentication) {

        User currentUser = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        borrowingService.extendDueDate(borrowingId, currentUser.getId(), additionalDays);
        return ResponseEntity.ok("Due date extended successfully");
    }

    @PostMapping("/{borrowingId}/lost")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<?> markAsLost(@PathVariable Long borrowingId, Authentication authentication) {
        User currentUser = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        borrowingService.markAsLost(borrowingId, currentUser.getId());
        return ResponseEntity.ok("Book marked as lost");
    }

    @PostMapping("/{borrowingId}/damaged")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<?> markAsDamaged(@PathVariable Long borrowingId, Authentication authentication) {
        User currentUser = userService.getUserByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        borrowingService.markAsDamaged(borrowingId, currentUser.getId());
        return ResponseEntity.ok("Book marked as damaged");
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<BorrowingRecord>> getOverdueBorrowings() {
        List<BorrowingRecord> overdueBooks = borrowingService.getOverdueBorrowings();
        return ResponseEntity.ok(overdueBooks);
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<BorrowingStats> getBorrowingStats() {
        long activeBorrowings = borrowingService.getActiveBorrowingsCount();
        long overdueBorrowings = borrowingService.getOverdueBorrowingsCount();
        long returnedBorrowings = borrowingService.getReturnedBorrowingsCount();

        return ResponseEntity.ok(new BorrowingStats(activeBorrowings, overdueBorrowings, returnedBorrowings));
    }

    @GetMapping("/user/{userId}/active")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<BorrowingRecord>> getUserActiveBorrowings(@PathVariable Long userId) {
        List<BorrowingRecord> borrowings = borrowingService.getActiveBorrowingsByUser(userId);
        return ResponseEntity.ok(borrowings);
    }

    @GetMapping("/user/{userId}/history")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<BorrowingRecord>> getUserBorrowingHistory(@PathVariable Long userId) {
        List<BorrowingRecord> history = borrowingService.getBorrowingHistoryByUser(userId);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/reports/most-borrowed")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<Object[]>> getMostBorrowedBooks() {
        List<Object[]> mostBorrowed = borrowingService.getMostBorrowedBooks();
        return ResponseEntity.ok(mostBorrowed);
    }

    @GetMapping("/reports/most-active-borrowers")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<Object[]>> getMostActiveBorrowers() {
        List<Object[]> mostActive = borrowingService.getMostActiveBorrowers();
        return ResponseEntity.ok(mostActive);
    }

    // Inner class for borrowing statistics
    public static class BorrowingStats {
        private long activeBorrowings;
        private long overdueBorrowings;
        private long returnedBorrowings;

        public BorrowingStats(long activeBorrowings, long overdueBorrowings, long returnedBorrowings) {
            this.activeBorrowings = activeBorrowings;
            this.overdueBorrowings = overdueBorrowings;
            this.returnedBorrowings = returnedBorrowings;
        }

        public long getActiveBorrowings() { return activeBorrowings; }
        public long getOverdueBorrowings() { return overdueBorrowings; }
        public long getReturnedBorrowings() { return returnedBorrowings; }
        public long getTotalBorrowings() { return activeBorrowings + overdueBorrowings + returnedBorrowings; }
    }
}
