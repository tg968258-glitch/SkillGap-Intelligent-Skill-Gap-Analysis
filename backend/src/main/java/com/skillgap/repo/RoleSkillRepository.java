package com.skillgap.repo;

import com.skillgap.model.RoleSkill;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleSkillRepository extends JpaRepository<RoleSkill, Long> {
    List<RoleSkill> findByRoleId(Long roleId);
    Optional<RoleSkill> findByRoleIdAndSkillId(Long roleId, Long skillId);
}
