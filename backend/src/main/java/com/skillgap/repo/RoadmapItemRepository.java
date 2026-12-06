package com.skillgap.repo;

import com.skillgap.model.RoadmapItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoadmapItemRepository extends JpaRepository<RoadmapItem, Long> {
}
