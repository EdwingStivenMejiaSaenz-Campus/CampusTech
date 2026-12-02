package com.campustech.repository;
import com.campustech.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ActivityLogRepository extends JpaRepository<ActivityLog,Long> {
    List<ActivityLog> findTop100ByOrderByOccurredAtDesc();
}
