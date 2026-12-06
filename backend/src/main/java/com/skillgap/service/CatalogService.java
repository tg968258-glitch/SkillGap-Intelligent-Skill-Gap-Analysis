package com.skillgap.service;

import com.skillgap.config.ApiException;
import com.skillgap.dto.Dtos.*;
import com.skillgap.engine.SkillGapEngine;
import com.skillgap.model.*;
import com.skillgap.repo.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CatalogService {
    private final SkillRepository skills;
    private final JobRoleRepository roles;
    private final RoleSkillRepository roleSkills;
    private final SkillPrerequisiteRepository prerequisites;

    public CatalogService(SkillRepository skills, JobRoleRepository roles, RoleSkillRepository roleSkills,
                          SkillPrerequisiteRepository prerequisites) {
        this.skills = skills;
        this.roles = roles;
        this.roleSkills = roleSkills;
        this.prerequisites = prerequisites;
    }

    // ---------- read ----------
    @Transactional(readOnly = true)
    public List<SkillDto> skills() {
        return skills.findAllByOrderByCategoryAscNameAsc().stream().map(CatalogService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<RoleSummaryDto> roles() {
        return roles.findAll(Sort.by("name")).stream()
                .map(r -> new RoleSummaryDto(r.id, r.name, r.description, roleSkills.findByRoleId(r.id).size()))
                .toList();
    }

    @Transactional(readOnly = true)
    public RoleDetailDto role(Long id) {
        JobRole role = roles.findById(id).orElseThrow(() -> ApiException.notFound("Role not found"));
        List<RequirementDto> reqs = roleSkills.findByRoleId(id).stream()
                .sorted(Comparator.comparingInt((RoleSkill r) -> r.weight).reversed().thenComparing(r -> r.skill.name))
                .map(r -> new RequirementDto(r.skill.id, r.skill.name, r.skill.category, r.requiredLevel, r.weight))
                .toList();
        return new RoleDetailDto(role.id, role.name, role.description, reqs);
    }

    @Transactional(readOnly = true)
    public Map<Long, Skill> skillMap() {
        return skills.findAll().stream().collect(Collectors.toMap(s -> s.id, Function.identity()));
    }

    /** skillId -> set of prerequisite skill ids */
    @Transactional(readOnly = true)
    public Map<Long, Set<Long>> prerequisiteMap() {
        Map<Long, Set<Long>> map = new HashMap<>();
        for (SkillPrerequisite p : prerequisites.findAll()) {
            map.computeIfAbsent(p.skill.id, k -> new HashSet<>()).add(p.prerequisite.id);
        }
        return map;
    }

    // ---------- admin ----------
    public SkillDto addSkill(AdminSkillRequest req) {
        if (skills.existsByNameIgnoreCase(req.name().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "Skill already exists");
        }
        Skill s = new Skill();
        s.name = req.name().trim();
        s.category = req.category().trim();
        s.description = req.description();
        return toDto(skills.save(s));
    }

    public RequirementDto setRoleSkill(Long roleId, AdminRoleSkillRequest req) {
        JobRole role = roles.findById(roleId).orElseThrow(() -> ApiException.notFound("Role not found"));
        Skill skill = skills.findById(req.skillId()).orElseThrow(() -> ApiException.notFound("Skill not found"));
        RoleSkill rs = roleSkills.findByRoleIdAndSkillId(roleId, skill.id).orElseGet(() -> {
            RoleSkill n = new RoleSkill();
            n.role = role;
            n.skill = skill;
            return n;
        });
        rs.requiredLevel = req.requiredLevel();
        rs.weight = req.weight();
        roleSkills.save(rs);
        return new RequirementDto(skill.id, skill.name, skill.category, rs.requiredLevel, rs.weight);
    }

    public void addPrerequisite(AdminPrerequisiteRequest req) {
        Skill skill = skills.findById(req.skillId()).orElseThrow(() -> ApiException.notFound("Skill not found"));
        Skill pre = skills.findById(req.prerequisiteId()).orElseThrow(() -> ApiException.notFound("Prerequisite skill not found"));
        if (prerequisites.existsBySkillIdAndPrerequisiteId(skill.id, pre.id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Prerequisite already exists");
        }
        if (SkillGapEngine.createsCycle(prerequisiteMap(), skill.id, pre.id)) {
            throw ApiException.badRequest("This prerequisite would create a circular dependency");
        }
        SkillPrerequisite p = new SkillPrerequisite();
        p.skill = skill;
        p.prerequisite = pre;
        prerequisites.save(p);
    }

    public static SkillDto toDto(Skill s) {
        return new SkillDto(s.id, s.name, s.category, s.description);
    }
}
