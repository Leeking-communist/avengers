package com.bubbletea.repository;

import com.bubbletea.model.Cup;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CupRepository extends JpaRepository<Cup, Long> {
    List<Cup> findByOrderIdOrderByIdAsc(Long orderId);
}
