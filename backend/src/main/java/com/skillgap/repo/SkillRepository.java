package com.skillgap.repo;

import com.skillgap.model.Skill;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    List<Skill> findAllByOrderByCategoryAscNameAsc();
    boolean existsByNameIgnoreCase(String name);
}
