package com.skillgap.service;

import com.skillgap.config.ApiException;
import com.skillgap.dto.Dtos.*;
import com.skillgap.engine.SkillGapEngine;
import com.skillgap.engine.SkillGapEngine.Requirement;
import com.skillgap.model.*;
import com.skillgap.repo.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AnalysisService {
    private final JobRoleRepository roles;
    private final RoleSkillRepository roleSkills;
    private final UserSkillRepository userSkills;

    public AnalysisService(JobRoleRepository roles, RoleSkillRepository roleSkills, UserSkillRepository userSkills) {
        this.roles = roles;
        this.roleSkills = roleSkills;
        this.userSkills = userSkills;
    }

    /** The explicitly requested role, otherwise the user's target role. */
    public JobRole resolveRole(User user, Long roleId) {
        if (roleId != null) {
            return roles.findById(roleId).orElseThrow(() -> ApiException.notFound("Role not found"));
        }
        if (user.targetRole == null) {
            throw ApiException.badRequest("Select a target career role first");
        }
        return user.targetRole;
    }

    public Map<Long, Integer> userLevels(Long userId) {
        return userSkills.findByUserId(userId).stream()
                .collect(Collectors.toMap(u -> u.skill.id, u -> u.proficiency));
    }

    public SkillGapEngine.Analysis engineAnalysis(JobRole role, Long userId) {
        List<Requirement> reqs = roleSkills.findByRoleId(role.id).stream()
                .map(r -> new Requirement(r.skill.id, r.skill.name, r.requiredLevel, r.weight))
                .toList();
        return SkillGapEngine.analyze(reqs, userLevels(userId));
    }

    public AnalysisDto analyze(User user, Long roleId) {
        JobRole role = resolveRole(user, roleId);
        Map<Long, String> categories = roleSkills.findByRoleId(role.id).stream()
                .collect(Collectors.toMap(r -> r.skill.id, r -> r.skill.category));
        SkillGapEngine.Analysis analysis = engineAnalysis(role, user.id);

        List<SkillResultDto> results = analysis.results().stream()
                .sorted(Comparator.comparingInt(SkillGapEngine.SkillResult::weight).reversed()
                        .thenComparing(SkillGapEngine.SkillResult::skillName))
                .map(r -> new SkillResultDto(r.skillId(), r.skillName(), categories.get(r.skillId()),
                        r.requiredLevel(), r.userLevel(), r.weight(), r.status().name(),
                        Math.round(r.contribution() * 100.0) / 100.0))
                .toList();
        int matched = (int) results.stream().filter(r -> r.status().equals("MATCHED")).count();
        int weak = (int) results.stream().filter(r -> r.status().equals("WEAK")).count();
        int missing = results.size() - matched - weak;
        return new AnalysisDto(role.id, role.name, role.description, analysis.matchPercent(),
                matched, weak, missing, results);
    }
}
