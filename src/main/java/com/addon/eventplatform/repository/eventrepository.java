package com.addon.eventplatform.repository;
import com.addon.eventplatform.model1.event;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface eventrepository extends JpaRepository<event, Long> {
    List<event> findByOrganizationIdOrderByIdDesc(Long orgId);
    Optional<event> findBySlug(String slug);
    boolean existsBySlug(String slug);
}

