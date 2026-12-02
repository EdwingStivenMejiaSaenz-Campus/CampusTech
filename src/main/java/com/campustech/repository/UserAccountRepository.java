package com.campustech.repository;
import com.campustech.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface UserAccountRepository extends JpaRepository<UserAccount,Long> {
    Optional<UserAccount> findByEmailIgnoreCase(String email);
    List<UserAccount> findByRoleAndActiveTrueOrderByFullNameAsc(Role role);
}
