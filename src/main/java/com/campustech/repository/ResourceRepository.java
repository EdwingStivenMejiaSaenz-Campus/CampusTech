package com.campustech.repository;
import com.campustech.model.*;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface ResourceRepository extends JpaRepository<Resource,Long> {
    Optional<Resource> findByCodeIgnoreCase(String code);
    List<Resource> findByManager_IdOrderByNameAsc(Long managerId);
    List<Resource> findAllByOrderByNameAsc();
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from Resource r where r.id=:id") Optional<Resource> findLockedById(@Param("id") Long id);
}
