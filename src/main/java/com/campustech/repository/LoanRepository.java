package com.campustech.repository;
import com.campustech.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface LoanRepository extends JpaRepository<Loan,Long> {
    Optional<Loan> findByBooking_Id(Long bookingId);
    List<Loan> findByBooking_Resource_IdAndStatus(Long resourceId,LoanStatus status);
    List<Loan> findByBooking_Resource_Manager_IdOrderByDeliveredAtDesc(Long managerId);
    List<Loan> findAllByOrderByDeliveredAtDesc();
}
