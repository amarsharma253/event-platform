package com.addon.eventplatform.repository;
import com.addon.eventplatform.model1.registration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface registrationrepository extends JpaRepository<registration, Long> {
    List<registration> findByEventIdOrderByRegisteredAtDesc(Long eventId);
    List<registration> findByEventOrganizationIdOrderByRegisteredAtDesc(Long orgId);
    long countByEventOrganizationId(Long orgId);
}
