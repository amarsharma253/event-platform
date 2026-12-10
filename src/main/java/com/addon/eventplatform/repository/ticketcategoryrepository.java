package com.addon.eventplatform.repository;
import com.addon.eventplatform.model1.ticketcategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ticketcategoryrepository extends JpaRepository<ticketcategory, Long> {
    List<ticketcategory> findByEventId(Long eventId);
}
