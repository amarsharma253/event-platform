package com.addon.eventplatform.repository;
import com.addon.eventplatform.model1.organization;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface organizationrepository extends JpaRepository<organization, Long> {
    Optional<organization> findByEmail(String email);
}


