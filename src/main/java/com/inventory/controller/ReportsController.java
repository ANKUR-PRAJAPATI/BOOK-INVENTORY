package com.inventory.controller;

import com.inventory.service.BookService;
import com.inventory.service.UserService;
import com.inventory.service.BorrowingService;
import com.inventory.service.ReservationService;
import com.inventory.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
public class ReportsController {

    @Autowired
    private BookService bookService;

    @Autowired
    private UserService userService;

    @Autowired
    private BorrowingService borrowingService;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private AuditLogService auditLogService;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStats> getDashboardStats() {
        // Book statistics
        long totalBooks = bookService.getTotalBookCount();
        long availableBooks = bookService.getAvailableBookCount();
        long lowStockBooks = bookService.getLowStockBookCount(2);
        long outOfStockBooks = bookService.getOutOfStockBookCount();

        // User statistics
        long totalUsers = userService.getActiveUserCount();
        long adminUsers = userService.getUserCountByRole(com.inventory.entity.User.UserRole.ADMIN);
        long staffUsers = userService.getUserCountByRole(com.inventory.entity.User.UserRole.STAFF);
        long viewerUsers = userService.getUserCountByRole(com.inventory.entity.User.UserRole.VIEWER);

        // Borrowing statistics
        long activeBorrowings = borrowingService.getActiveBorrowingsCount();
        long overdueBorrowings = borrowingService.getOverdueBorrowingsCount();
        long returnedBorrowings = borrowingService.getReturnedBorrowingsCount();

        // Reservation statistics
        long activeReservations = reservationService.getActiveReservationsCount();
        long fulfilledReservations = reservationService.getFulfilledReservationsCount();
        long expiredReservations = reservationService.getExpiredReservationsCount();

        // Audit log statistics
        long totalAuditLogs = auditLogService.getTotalAuditLogs();

        DashboardStats stats = new DashboardStats(
                totalBooks, availableBooks, lowStockBooks, outOfStockBooks,
                totalUsers, adminUsers, staffUsers, viewerUsers,
                activeBorrowings, overdueBorrowings, returnedBorrowings,
                activeReservations, fulfilledReservations, expiredReservations,
                totalAuditLogs
        );

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/books")
    public ResponseEntity<BookReports> getBookReports(
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Boolean inStock) {

        // Genre distribution
        List<Object[]> genreDistribution = bookService.getBooksByGenre();

        // Publication year distribution
        List<Object[]> publicationYearDistribution = bookService.getBooksByPublicationYear();

        // Stock status distribution
        List<Object[]> stockStatusDistribution = bookService.getBooksByStockStatus();

        // Most borrowed books
        List<Object[]> mostBorrowedBooks = borrowingService.getMostBorrowedBooks();

        // Most reserved books
        List<Object[]> mostReservedBooks = reservationService.getMostReservedBooks();

        // Filtered results if parameters provided
        List<com.inventory.entity.Book> filteredBooks = null;
        if (genre != null || year != null || inStock != null) {
            filteredBooks = bookService.searchBooksAdvanced(genre, null, null, null, null, year, inStock);
        }

        BookReports reports = new BookReports(
                genreDistribution,
                publicationYearDistribution,
                stockStatusDistribution,
                mostBorrowedBooks,
                mostReservedBooks,
                filteredBooks
        );

        return ResponseEntity.ok(reports);
    }

    @GetMapping("/users")
    public ResponseEntity<UserReports> getUserReports(
            @RequestParam(required = false) com.inventory.entity.User.UserRole role) {

        // User role distribution
        List<Object[]> roleDistribution = userService.getUserDistributionByRole();

        // Most active borrowers
        List<Object[]> mostActiveBorrowers = borrowingService.getMostActiveBorrowers();

        // Most active reservers
        List<Object[]> mostActiveReservers = reservationService.getMostActiveReservers();

        // Users with overdue books
        List<Object[]> usersWithOverdueBooks = borrowingService.getUsersWithOverdueBooks();

        UserReports reports = new UserReports(
                roleDistribution,
                mostActiveBorrowers,
                mostActiveReservers,
                usersWithOverdueBooks
        );

        return ResponseEntity.ok(reports);
    }

    @GetMapping("/borrowings")
    public ResponseEntity<BorrowingReports> getBorrowingReports(
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate) {

        LocalDateTime start = startDate != null ? startDate : LocalDateTime.now().minusMonths(1);
        LocalDateTime end = endDate != null ? endDate : LocalDateTime.now();

        // Borrowing trends over time
        List<Object[]> borrowingTrends = borrowingService.getBorrowingTrends(start, end);

        // Overdue analysis
        List<Object[]> overdueAnalysis = borrowingService.getOverdueAnalysis();

        // Average borrowing duration
        Double averageBorrowingDuration = borrowingService.getAverageBorrowingDuration();

        // Peak borrowing hours
        List<Object[]> peakBorrowingHours = borrowingService.getPeakBorrowingHours();

        BorrowingReports reports = new BorrowingReports(
                borrowingTrends,
                overdueAnalysis,
                averageBorrowingDuration,
                peakBorrowingHours
        );

        return ResponseEntity.ok(reports);
    }

    @GetMapping("/reservations")
    public ResponseEntity<ReservationReports> getReservationReports(
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate) {

        LocalDateTime start = startDate != null ? startDate : LocalDateTime.now().minusMonths(1);
        LocalDateTime end = endDate != null ? endDate : LocalDateTime.now();

        // Reservation trends over time
        List<Object[]> reservationTrends = reservationService.getReservationTrends(start, end);

        // Reservation fulfillment rate
        Double fulfillmentRate = reservationService.getFulfillmentRate();

        // Average waiting time
        Double averageWaitingTime = reservationService.getAverageWaitingTime();

        // Reservation expiry analysis
        List<Object[]> expiryAnalysis = reservationService.getExpiryAnalysis();

        ReservationReports reports = new ReservationReports(
                reservationTrends,
                fulfillmentRate,
                averageWaitingTime,
                expiryAnalysis
        );

        return ResponseEntity.ok(reports);
    }

    @GetMapping("/activity")
    public ResponseEntity<ActivityReports> getActivityReports(
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate,
            @RequestParam(required = false) String action) {

        LocalDateTime start = startDate != null ? startDate : LocalDateTime.now().minusDays(7);
        LocalDateTime end = endDate != null ? endDate : LocalDateTime.now();

        // Activity trends
        List<Object[]> activityTrends = auditLogService.getActivityTrends(start, end);

        // Most active users
        List<Object[]> mostActiveUsers = auditLogService.getMostActiveUsers(start, end);

        // Action distribution
        List<Object[]> actionDistribution = auditLogService.getActionDistribution(action);

        // Recent activities
        List<com.inventory.entity.AuditLog> recentActivities = auditLogService.getRecentAuditLogs(100);

        ActivityReports reports = new ActivityReports(
                activityTrends,
                mostActiveUsers,
                actionDistribution,
                recentActivities
        );

        return ResponseEntity.ok(reports);
    }

    @GetMapping("/inventory")
    public ResponseEntity<InventoryReports> getInventoryReports() {
        // Stock levels
        List<Object[]> stockLevels = bookService.getStockLevelDistribution();

        // Books needing restock
        // List<com.inventory.entity.Book> booksNeedingRestock = bookService.getBooksNeedingRestock(0);
        List<com.inventory.entity.Book> booksNeedingRestock = Collections.emptyList();

        // High demand books (frequently borrowed)
        List<Object[]> highDemandBooks = bookService.getHighDemandBooks();

        // Low circulation books (rarely borrowed)
        List<Object[]> lowCirculationBooks = bookService.getLowCirculationBooks();

        // Genre performance
        List<Object[]> genrePerformance = bookService.getGenrePerformance();

        InventoryReports reports = new InventoryReports(
                stockLevels,
                booksNeedingRestock,
                highDemandBooks,
                lowCirculationBooks,
                genrePerformance
        );

        return ResponseEntity.ok(reports);
    }

    // Response DTOs
    public static class DashboardStats {
        private long totalBooks;
        private long availableBooks;
        private long lowStockBooks;
        private long outOfStockBooks;
        private long totalUsers;
        private long adminUsers;
        private long staffUsers;
        private long viewerUsers;
        private long activeBorrowings;
        private long overdueBorrowings;
        private long returnedBorrowings;
        private long activeReservations;
        private long fulfilledReservations;
        private long expiredReservations;
        private long totalAuditLogs;

        public DashboardStats(long totalBooks, long availableBooks, long lowStockBooks, long outOfStockBooks,
                            long totalUsers, long adminUsers, long staffUsers, long viewerUsers,
                            long activeBorrowings, long overdueBorrowings, long returnedBorrowings,
                            long activeReservations, long fulfilledReservations, long expiredReservations,
                            long totalAuditLogs) {
            this.totalBooks = totalBooks;
            this.availableBooks = availableBooks;
            this.lowStockBooks = lowStockBooks;
            this.outOfStockBooks = outOfStockBooks;
            this.totalUsers = totalUsers;
            this.adminUsers = adminUsers;
            this.staffUsers = staffUsers;
            this.viewerUsers = viewerUsers;
            this.activeBorrowings = activeBorrowings;
            this.overdueBorrowings = overdueBorrowings;
            this.returnedBorrowings = returnedBorrowings;
            this.activeReservations = activeReservations;
            this.fulfilledReservations = fulfilledReservations;
            this.expiredReservations = expiredReservations;
            this.totalAuditLogs = totalAuditLogs;
        }

        // Getters
        public long getTotalBooks() { return totalBooks; }
        public long getAvailableBooks() { return availableBooks; }
        public long getLowStockBooks() { return lowStockBooks; }
        public long getOutOfStockBooks() { return outOfStockBooks; }
        public long getTotalUsers() { return totalUsers; }
        public long getAdminUsers() { return adminUsers; }
        public long getStaffUsers() { return staffUsers; }
        public long getViewerUsers() { return viewerUsers; }
        public long getActiveBorrowings() { return activeBorrowings; }
        public long getOverdueBorrowings() { return overdueBorrowings; }
        public long getReturnedBorrowings() { return returnedBorrowings; }
        public long getActiveReservations() { return activeReservations; }
        public long getFulfilledReservations() { return fulfilledReservations; }
        public long getExpiredReservations() { return expiredReservations; }
        public long getTotalAuditLogs() { return totalAuditLogs; }
    }

    public static class BookReports {
        private List<Object[]> genreDistribution;
        private List<Object[]> publicationYearDistribution;
        private List<Object[]> stockStatusDistribution;
        private List<Object[]> mostBorrowedBooks;
        private List<Object[]> mostReservedBooks;
        private List<com.inventory.entity.Book> filteredBooks;

        public BookReports(List<Object[]> genreDistribution, List<Object[]> publicationYearDistribution,
                          List<Object[]> stockStatusDistribution, List<Object[]> mostBorrowedBooks,
                          List<Object[]> mostReservedBooks, List<com.inventory.entity.Book> filteredBooks) {
            this.genreDistribution = genreDistribution;
            this.publicationYearDistribution = publicationYearDistribution;
            this.stockStatusDistribution = stockStatusDistribution;
            this.mostBorrowedBooks = mostBorrowedBooks;
            this.mostReservedBooks = mostReservedBooks;
            this.filteredBooks = filteredBooks;
        }

        // Getters
        public List<Object[]> getGenreDistribution() { return genreDistribution; }
        public List<Object[]> getPublicationYearDistribution() { return publicationYearDistribution; }
        public List<Object[]> getStockStatusDistribution() { return stockStatusDistribution; }
        public List<Object[]> getMostBorrowedBooks() { return mostBorrowedBooks; }
        public List<Object[]> getMostReservedBooks() { return mostReservedBooks; }
        public List<com.inventory.entity.Book> getFilteredBooks() { return filteredBooks; }
    }

    public static class UserReports {
        private List<Object[]> roleDistribution;
        private List<Object[]> mostActiveBorrowers;
        private List<Object[]> mostActiveReservers;
        private List<Object[]> usersWithOverdueBooks;

        public UserReports(List<Object[]> roleDistribution, List<Object[]> mostActiveBorrowers,
                          List<Object[]> mostActiveReservers, List<Object[]> usersWithOverdueBooks) {
            this.roleDistribution = roleDistribution;
            this.mostActiveBorrowers = mostActiveBorrowers;
            this.mostActiveReservers = mostActiveReservers;
            this.usersWithOverdueBooks = usersWithOverdueBooks;
        }

        // Getters
        public List<Object[]> getRoleDistribution() { return roleDistribution; }
        public List<Object[]> getMostActiveBorrowers() { return mostActiveBorrowers; }
        public List<Object[]> getMostActiveReservers() { return mostActiveReservers; }
        public List<Object[]> getUsersWithOverdueBooks() { return usersWithOverdueBooks; }
    }

    public static class BorrowingReports {
        private List<Object[]> borrowingTrends;
        private List<Object[]> overdueAnalysis;
        private Double averageBorrowingDuration;
        private List<Object[]> peakBorrowingHours;

        public BorrowingReports(List<Object[]> borrowingTrends, List<Object[]> overdueAnalysis,
                               Double averageBorrowingDuration, List<Object[]> peakBorrowingHours) {
            this.borrowingTrends = borrowingTrends;
            this.overdueAnalysis = overdueAnalysis;
            this.averageBorrowingDuration = averageBorrowingDuration;
            this.peakBorrowingHours = peakBorrowingHours;
        }

        // Getters
        public List<Object[]> getBorrowingTrends() { return borrowingTrends; }
        public List<Object[]> getOverdueAnalysis() { return overdueAnalysis; }
        public Double getAverageBorrowingDuration() { return averageBorrowingDuration; }
        public List<Object[]> getPeakBorrowingHours() { return peakBorrowingHours; }
    }

    public static class ReservationReports {
        private List<Object[]> reservationTrends;
        private Double fulfillmentRate;
        private Double averageWaitingTime;
        private List<Object[]> expiryAnalysis;

        public ReservationReports(List<Object[]> reservationTrends, Double fulfillmentRate,
                                 Double averageWaitingTime, List<Object[]> expiryAnalysis) {
            this.reservationTrends = reservationTrends;
            this.fulfillmentRate = fulfillmentRate;
            this.averageWaitingTime = averageWaitingTime;
            this.expiryAnalysis = expiryAnalysis;
        }

        // Getters
        public List<Object[]> getReservationTrends() { return reservationTrends; }
        public Double getFulfillmentRate() { return fulfillmentRate; }
        public Double getAverageWaitingTime() { return averageWaitingTime; }
        public List<Object[]> getExpiryAnalysis() { return expiryAnalysis; }
    }

    public static class ActivityReports {
        private List<Object[]> activityTrends;
        private List<Object[]> mostActiveUsers;
        private List<Object[]> actionDistribution;
        private List<com.inventory.entity.AuditLog> recentActivities;

        public ActivityReports(List<Object[]> activityTrends, List<Object[]> mostActiveUsers,
                              List<Object[]> actionDistribution, List<com.inventory.entity.AuditLog> recentActivities) {
            this.activityTrends = activityTrends;
            this.mostActiveUsers = mostActiveUsers;
            this.actionDistribution = actionDistribution;
            this.recentActivities = recentActivities;
        }

        // Getters
        public List<Object[]> getActivityTrends() { return activityTrends; }
        public List<Object[]> getMostActiveUsers() { return mostActiveUsers; }
        public List<Object[]> getActionDistribution() { return actionDistribution; }
        public List<com.inventory.entity.AuditLog> getRecentActivities() { return recentActivities; }
    }

    public static class InventoryReports {
        private List<Object[]> stockLevels;
        private List<com.inventory.entity.Book> booksNeedingRestock;
        private List<Object[]> highDemandBooks;
        private List<Object[]> lowCirculationBooks;
        private List<Object[]> genrePerformance;

        public InventoryReports(List<Object[]> stockLevels, List<com.inventory.entity.Book> booksNeedingRestock,
                               List<Object[]> highDemandBooks, List<Object[]> lowCirculationBooks,
                               List<Object[]> genrePerformance) {
            this.stockLevels = stockLevels;
            this.booksNeedingRestock = booksNeedingRestock;
            this.highDemandBooks = highDemandBooks;
            this.lowCirculationBooks = lowCirculationBooks;
            this.genrePerformance = genrePerformance;
        }

        // Getters
        public List<Object[]> getStockLevels() { return stockLevels; }
        public List<com.inventory.entity.Book> getBooksNeedingRestock() { return booksNeedingRestock; }
        public List<Object[]> getHighDemandBooks() { return highDemandBooks; }
        public List<Object[]> getLowCirculationBooks() { return lowCirculationBooks; }
        public List<Object[]> getGenrePerformance() { return genrePerformance; }
    }
}
