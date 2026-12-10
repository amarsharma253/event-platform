package com.addon.eventplatform.repository;
import com.addon.eventplatform.model1.formfield;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface formfieldrepository extends JpaRepository<formfield, Long> {
    List<formfield> findByEventIdOrderBySortOrderAsc(Long eventId);
}

