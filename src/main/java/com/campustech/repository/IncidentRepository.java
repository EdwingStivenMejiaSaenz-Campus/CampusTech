package com.campustech.repository;
import com.campustech.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface IncidentRepository extends JpaRepository<Incident,Long> {
    List<Incident> findByResource_IdOrderByOccurredAtDesc(Long resourceId);
}
