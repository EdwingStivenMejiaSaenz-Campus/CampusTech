package com.campustech.repository;
import com.campustech.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.*;
public interface BookingRepository extends JpaRepository<Booking,Long> {
    List<Booking> findByRequester_IdOrderByCreatedAtDesc(Long requesterId);
    List<Booking> findByResource_Manager_IdOrderByCreatedAtDesc(Long managerId);
    List<Booking> findAllByOrderByCreatedAtDesc();
    List<Booking> findByResource_IdAndStatusAndStartAtLessThanAndEndAtGreaterThan(Long resourceId,BookingStatus status,LocalDateTime endAt,LocalDateTime startAt);
    Optional<Booking> findByQrToken(String qrToken);
}
