package com.skillgap.service;

import com.skillgap.config.ApiException;
import com.skillgap.dto.Dtos.*;
import com.skillgap.model.*;
import com.skillgap.repo.*;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProfileService {
    private final UserRepository users;
    private final SkillRepository skills;
    private final JobRoleRepository roles;
    private final UserSkillRepository userSkills;
    private final RoadmapRepository roadmaps;

    public ProfileService(UserRepository users, SkillRepository skills, JobRoleRepository roles,
                          UserSkillRepository userSkills, RoadmapRepository roadmaps) {
        this.users = users;
        this.skills = skills;
        this.roles = roles;
        this.userSkills = userSkills;
        this.roadmaps = roadmaps;
    }

    @Transactional(readOnly = true)
    public List<UserSkillDto> skills(User user) {
        return userSkills.findByUserId(user.id).stream()
                .sorted(Comparator.comparing((UserSkill u) -> u.skill.category).thenComparing(u -> u.skill.name))
                .map(ProfileService::toDto)
                .toList();
    }

    /** Adds the skill or updates its proficiency (a skill can only exist once per user). */
    public UserSkillDto saveSkill(User user, UserSkillRequest req) {
        Skill skill = skills.findById(req.skillId()).orElseThrow(() -> ApiException.notFound("Skill not found"));
        UserSkill us = userSkills.findByUserIdAndSkillId(user.id, skill.id).orElseGet(() -> {
            UserSkill n = new UserSkill();
            n.user = user;
            n.skill = skill;
            return n;
        });
        us.proficiency = req.proficiency();
        us.updatedAt = Instant.now();
        return toDto(userSkills.save(us));
    }

    public void removeSkill(User user, Long skillId) {
        userSkills.findByUserIdAndSkillId(user.id, skillId).ifPresent(userSkills::delete);
    }

    /** Changing the target role discards the old roadmap because it belongs to the previous role. */
    public UserDto setTargetRole(User user, Long roleId) {
        JobRole role = roles.findById(roleId).orElseThrow(() -> ApiException.notFound("Role not found"));
        User managed = users.findById(user.id).orElseThrow(() -> ApiException.notFound("User not found"));
        boolean changed = managed.targetRole == null || !managed.targetRole.id.equals(role.id);
        managed.targetRole = role;
        users.save(managed);
        if (changed) {
            roadmaps.deleteAll(roadmaps.findByUserId(managed.id));
        }
        return AuthService.toDto(managed);
    }

    public static UserSkillDto toDto(UserSkill u) {
        return new UserSkillDto(u.skill.id, u.skill.name, u.skill.category, u.proficiency);
    }
}
