package com.skillgap.service;

import com.skillgap.dto.Dtos.*;
import com.skillgap.model.*;
import com.skillgap.repo.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final AnalysisService analysis;
    private final RoadmapService roadmapService;
    private final RoadmapRepository roadmaps;
    private final UserSkillRepository userSkills;

    public DashboardService(AnalysisService analysis, RoadmapService roadmapService,
                            RoadmapRepository roadmaps, UserSkillRepository userSkills) {
        this.analysis = analysis;
        this.roadmapService = roadmapService;
        this.roadmaps = roadmaps;
        this.userSkills = userSkills;
    }

    public DashboardDto dashboard(User user) {
        int known = userSkills.findByUserId(user.id).size();
        if (user.targetRole == null) {
            return new DashboardDto(user.name, null, null, 0, 0, 0, 0, known, 0, 0, 0, 0, List.of(), List.of());
        }
        AnalysisDto a = analysis.analyze(user, null);

        RoadmapDto roadmap = roadmaps.findFirstByUserIdOrderByCreatedAtDesc(user.id)
                .filter(r -> r.role.id.equals(user.targetRole.id))
                .map(roadmapService::toDto)
                .orElse(null);

        int total = 0, completed = 0, inProgress = 0;
        double progress = 0;
        List<RoadmapItemDto> next = List.of();
        if (roadmap != null) {
            total = roadmap.total();
            completed = roadmap.completed();
            inProgress = (int) roadmap.items().stream().filter(i -> i.status().equals("IN_PROGRESS")).count();
            progress = roadmap.progressPercent();
            next = roadmap.items().stream().filter(i -> !i.status().equals("COMPLETED")).limit(3).toList();
        }

        Map<String, double[]> byCategory = new TreeMap<>();
        for (SkillResultDto r : a.results()) {
            double[] sums = byCategory.computeIfAbsent(r.category(), k -> new double[2]);
            sums[0] += r.contribution();
            sums[1] += r.weight();
        }
        List<CategoryReadinessDto> categories = byCategory.entrySet().stream()
                .map(e -> new CategoryReadinessDto(e.getKey(), Math.round(e.getValue()[0] / e.getValue()[1] * 1000.0) / 10.0))
                .toList();

        return new DashboardDto(user.name, a.roleId(), a.roleName(), a.matchPercent(), a.matched(), a.weak(),
                a.missing(), known, total, completed, inProgress, progress, categories, next);
    }
}
