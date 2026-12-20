package com.voltfix.repository;

import com.voltfix.entity.Booking;
import com.voltfix.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByBookingCodeIgnoreCase(String bookingCode);
    Optional<Booking> findByBookingCodeIgnoreCaseAndCustomerPhone(String bookingCode, String customerPhone);
    List<Booking> findAllByOrderByCreatedAtDesc();
    List<Booking> findByStatusOrderByCreatedAtDesc(BookingStatus status);
    List<Booking> findByBranchIdOrderByCreatedAtDesc(Long branchId);
    List<Booking> findByAssignedMechanicIdOrderByCreatedAtDesc(Long mechanicId);
    List<Booking> findByAssignedMechanicIdOrBranchIdOrderByCreatedAtDesc(Long mechanicId, Long branchId);
    long countByStatus(BookingStatus status);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.status = :status")
    BigDecimal sumTotalByStatus(@Param("status") BookingStatus status);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.status <> 'CANCELLED'")
    BigDecimal sumAllActiveRevenue();
}
