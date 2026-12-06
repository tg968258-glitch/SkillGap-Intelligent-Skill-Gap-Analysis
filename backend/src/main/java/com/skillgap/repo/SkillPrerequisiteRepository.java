package com.skillgap.repo;

import com.skillgap.model.SkillPrerequisite;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillPrerequisiteRepository extends JpaRepository<SkillPrerequisite, Long> {
    boolean existsBySkillIdAndPrerequisiteId(Long skillId, Long prerequisiteId);
}
