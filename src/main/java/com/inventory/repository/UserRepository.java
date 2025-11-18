package com.inventory.repository;

import com.inventory.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.isActive = true")
    List<User> findAllActiveUsers();

    // Commented out complex queries to fix startup issue
    // @Query("SELECT u FROM User u WHERE u.isActive = true AND u.role = :role")
    // List<User> findActiveUsersByRole(@Param("role") User.UserRole role);

    // @Query("SELECT u FROM User u WHERE u.isActive = true AND " +
    //        "(LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
    //        "LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
    //        "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
    //        "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    // List<User> searchActiveUsers(@Param("keyword") String keyword);

    // @Query("SELECT COUNT(u) FROM User u WHERE u.isActive = true")
    // long countActiveUsers();

    // @Query("SELECT COUNT(u) FROM User u WHERE u.isActive = true AND u.role = :role")
    // long countActiveUsersByRole(@Param("role") User.UserRole role);

    // @Query("SELECT u.role, COUNT(u) FROM User u WHERE u.isActive = true GROUP BY u.role ORDER BY COUNT(u) DESC")
    // List<Object[]> getUserDistributionByRole();
}
