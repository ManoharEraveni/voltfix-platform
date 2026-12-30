package com.voltfix.repository;

import com.voltfix.entity.Booking;
import com.voltfix.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Collection;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByBookingCodeIgnoreCase(String bookingCode);
    Optional<Booking> findByBookingCodeIgnoreCaseAndCustomerPhone(String bookingCode, String customerPhone);
    List<Booking> findAllByOrderByCreatedAtDesc();
    List<Booking> findByStatusOrderByCreatedAtDesc(BookingStatus status);
    List<Booking> findByBranchIdOrderByCreatedAtDesc(Long branchId);
    List<Booking> findByAssignedMechanicIdOrderByCreatedAtDesc(Long mechanicId);
    List<Booking> findByAssignedMechanicIdOrBranchIdOrderByCreatedAtDesc(Long mechanicId, Long branchId);

    boolean existsByAssignedMechanicIdAndStatusNotInAndIdNot(Long mechanicId,
                                                               Collection<BookingStatus> closedStatuses,
                                                               Long bookingId);

    boolean existsByAssignedMechanicIdAndStatusNotIn(Long mechanicId, Collection<BookingStatus> closedStatuses);

    @Query("SELECT DISTINCT b.assignedMechanic.id FROM Booking b WHERE b.branch.id = :branchId " +
            "AND b.assignedMechanic IS NOT NULL AND b.status NOT IN (:completed, :cancelled)")
    List<Long> findBusyMechanicIdsByBranchId(@Param("branchId") Long branchId,
                                              @Param("completed") BookingStatus completed,
                                              @Param("cancelled") BookingStatus cancelled);

    @Query("SELECT b FROM Booking b WHERE b.branch.id = :branchId AND ((b.assignedMechanic IS NULL AND b.status <> :completed AND b.status <> :cancelled) OR b.assignedMechanic.id = :mechanicId) ORDER BY b.createdAt DESC")
    List<Booking> findAvailableOrAssignedToMechanic(@Param("branchId") Long branchId, @Param("mechanicId") Long mechanicId,
                                                     @Param("completed") BookingStatus completed,
                                                     @Param("cancelled") BookingStatus cancelled);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :id")
    Optional<Booking> findByIdForUpdate(@Param("id") Long id);
    long countByStatus(BookingStatus status);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.status = :status")
    BigDecimal sumTotalByStatus(@Param("status") BookingStatus status);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.status <> 'CANCELLED'")
    BigDecimal sumAllActiveRevenue();
}
