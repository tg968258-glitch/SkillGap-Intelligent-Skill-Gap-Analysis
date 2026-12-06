package com.skillgap.service;

import com.skillgap.config.ApiException;
import com.skillgap.dto.Dtos.*;
import com.skillgap.engine.SkillGapEngine;
import com.skillgap.model.*;
import com.skillgap.repo.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RoadmapService {
    private final AnalysisService analysis;
    private final CatalogService catalog;
    private final RoadmapRepository roadmaps;
    private final RoadmapItemRepository items;
    private final UserSkillRepository userSkills;
    private final LearningResourceRepository resources;

    public RoadmapService(AnalysisService analysis, CatalogService catalog, RoadmapRepository roadmaps,
                          RoadmapItemRepository items, UserSkillRepository userSkills,
                          LearningResourceRepository resources) {
        this.analysis = analysis;
        this.catalog = catalog;
        this.roadmaps = roadmaps;
        this.items = items;
        this.userSkills = userSkills;
        this.resources = resources;
    }

    /** Generates a fresh prerequisite-ordered roadmap for the user's target role. */
    public RoadmapDto generate(User user) {
        JobRole role = analysis.resolveRole(user, null);
        SkillGapEngine.Analysis result = analysis.engineAnalysis(role, user.id);
        Map<Long, Skill> skillsById = catalog.skillMap();
        Map<Long, String> names = skillsById.values().stream().collect(Collectors.toMap(s -> s.id, s -> s.name));
        List<SkillGapEngine.RoadmapStep> steps = SkillGapEngine.buildRoadmap(
                result, analysis.userLevels(user.id), catalog.prerequisiteMap(), names);

        roadmaps.deleteAll(roadmaps.findByUserId(user.id));
        roadmaps.flush();

        Roadmap roadmap = new Roadmap();
        roadmap.user = user;
        roadmap.role = role;
        for (SkillGapEngine.RoadmapStep step : steps) {
            RoadmapItem item = new RoadmapItem();
            item.roadmap = roadmap;
            item.skill = skillsById.get(step.skillId());
            item.priority = step.priority();
            item.currentLevel = step.currentLevel();
            item.targetLevel = step.targetLevel();
            item.reason = step.reason();
            roadmap.items.add(item);
        }
        return toDto(roadmaps.save(roadmap));
    }

    @Transactional(readOnly = true)
    public RoadmapDto current(User user) {
        Roadmap roadmap = roadmaps.findFirstByUserIdOrderByCreatedAtDesc(user.id)
                .orElseThrow(() -> ApiException.notFound("No roadmap generated yet"));
        return toDto(roadmap);
    }

    /** Updates an item's status. Completing an item raises the user's proficiency to the target level. */
    public RoadmapDto updateStatus(User user, Long itemId, String statusText) {
        RoadmapItem.Status status;
        try {
            status = RoadmapItem.Status.valueOf(statusText.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw ApiException.badRequest("Status must be NOT_STARTED, IN_PROGRESS or COMPLETED");
        }
        RoadmapItem item = items.findById(itemId)
                .filter(i -> i.roadmap.user.id.equals(user.id))
                .orElseThrow(() -> ApiException.notFound("Roadmap item not found"));
        item.status = status;
        items.save(item);

        if (status == RoadmapItem.Status.COMPLETED) {
            UserSkill us = userSkills.findByUserIdAndSkillId(user.id, item.skill.id).orElseGet(() -> {
                UserSkill n = new UserSkill();
                n.user = user;
                n.skill = item.skill;
                return n;
            });
            us.proficiency = Math.max(us.proficiency, item.targetLevel);
            us.updatedAt = java.time.Instant.now();
            userSkills.save(us);
        }
        return toDto(item.roadmap);
    }

    public RoadmapDto toDto(Roadmap roadmap) {
        List<RoadmapItemDto> list = roadmap.items.stream().map(this::itemDto).toList();
        int total = list.size();
        int completed = (int) list.stream().filter(i -> i.status().equals("COMPLETED")).count();
        double progress = total == 0 ? 100.0 : Math.round(completed * 1000.0 / total) / 10.0;
        return new RoadmapDto(roadmap.id, roadmap.role.id, roadmap.role.name, roadmap.createdAt,
                total, completed, progress, list);
    }

    private RoadmapItemDto itemDto(RoadmapItem i) {
        List<ResourceDto> res = resources.findBySkillId(i.skill.id).stream()
                .map(r -> new ResourceDto(r.title, r.url)).toList();
        return new RoadmapItemDto(i.id, i.priority, i.skill.id, i.skill.name, i.skill.category,
                i.status.name(), i.currentLevel, i.targetLevel, i.reason, res);
    }
}
