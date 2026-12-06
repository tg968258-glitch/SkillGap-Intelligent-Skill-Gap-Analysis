package com.skillgap.repo;

import com.skillgap.model.Roadmap;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoadmapRepository extends JpaRepository<Roadmap, Long> {
    Optional<Roadmap> findFirstByUserIdOrderByCreatedAtDesc(Long userId);
    List<Roadmap> findByUserId(Long userId);
}
