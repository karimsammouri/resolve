package com.karimsammouri.resolve.repository;

import com.karimsammouri.resolve.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByIdAndOrganization_Id(Long userId, Long organizationId);
    Optional<User> findByIdAndOrganization_IdAndIsEnabledTrue(Long userId, Long organizationId);
    Optional<User> findByEmail(String email);
    Page<User> findByOrganization_Id(Long organizationId, Pageable pageable);
    List<User> findByOrganization_IdAndIsEnabledTrueOrderByNameAscIdAsc(Long organizationId);
    boolean existsByEmail(String email);
}
