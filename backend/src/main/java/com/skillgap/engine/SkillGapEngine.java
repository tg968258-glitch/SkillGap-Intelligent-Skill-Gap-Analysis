package com.skillgap.engine;

import java.util.*;

/**
 * Core analysis logic (framework independent so it can be unit tested in isolation).
 *
 *  Contribution(i) = Weight(i) x min(UserLevel(i) / RequiredLevel(i), 1)
 *  Match %         = sum(Contribution) / sum(Weight) x 100
 */
public final class SkillGapEngine {

    private SkillGapEngine() {}

    public enum Status { MATCHED, WEAK, MISSING }

    public record Requirement(long skillId, String skillName, int requiredLevel, int weight) {}

    public record SkillResult(long skillId, String skillName, int requiredLevel, int userLevel,
                              int weight, Status status, double contribution) {}

    public record Analysis(double matchPercent, List<SkillResult> results) {}

    public record RoadmapStep(long skillId, String skillName, int priority,
                              int currentLevel, int targetLevel, String reason) {}

    public static String levelName(int level) {
        return switch (level) {
            case 0 -> "None";
            case 1 -> "Beginner";
            case 2 -> "Intermediate";
            default -> "Advanced";
        };
    }

    /** Compares role requirements with the user's skill levels. */
    public static Analysis analyze(List<Requirement> requirements, Map<Long, Integer> userLevels) {
        List<SkillResult> results = new ArrayList<>();
        double earned = 0;
        double total = 0;
        for (Requirement r : requirements) {
            int user = userLevels.getOrDefault(r.skillId(), 0);
            double contribution = r.weight() * Math.min((double) user / r.requiredLevel(), 1.0);
            Status status = user >= r.requiredLevel() ? Status.MATCHED
                    : user > 0 ? Status.WEAK : Status.MISSING;
            results.add(new SkillResult(r.skillId(), r.skillName(), r.requiredLevel(), user,
                    r.weight(), status, contribution));
            earned += contribution;
            total += r.weight();
        }
        double percent = total == 0 ? 0 : Math.round(earned / total * 1000.0) / 10.0;
        return new Analysis(percent, results);
    }

    private static final class Candidate {
        final long id; final String name; final int weight; final int current; final int target; final String reason;
        Candidate(long id, String name, int weight, int current, int target, String reason) {
            this.id = id; this.name = name; this.weight = weight; this.current = current;
            this.target = target; this.reason = reason;
        }
    }

    /**
     * Builds a prerequisite-aware learning order for the weak and missing skills.
     *  1. candidates = weak + missing skills
     *  2. add unmet prerequisites (transitively)
     *  3. depth = length of the longest prerequisite chain inside the candidate set
     *  4. sort by depth, then importance (weight), then size of the gap, then name
     *
     * @param prerequisites skillId -> ids of skills that must be learned first
     */
    public static List<RoadmapStep> buildRoadmap(Analysis analysis, Map<Long, Integer> userLevels,
                                                 Map<Long, Set<Long>> prerequisites, Map<Long, String> skillNames) {
        Map<Long, Candidate> candidates = new LinkedHashMap<>();
        for (SkillResult r : analysis.results()) {
            if (r.status() == Status.MATCHED) continue;
            String reason = r.status() == Status.MISSING
                    ? "Missing - role needs " + levelName(r.requiredLevel()) + " level"
                    : "Weak - improve from " + levelName(r.userLevel()) + " to " + levelName(r.requiredLevel());
            candidates.put(r.skillId(), new Candidate(r.skillId(), r.skillName(), r.weight(),
                    r.userLevel(), r.requiredLevel(), reason));
        }

        Deque<Long> queue = new ArrayDeque<>(candidates.keySet());
        while (!queue.isEmpty()) {
            long skill = queue.poll();
            for (long pre : prerequisites.getOrDefault(skill, Set.of())) {
                if (candidates.containsKey(pre) || userLevels.getOrDefault(pre, 0) >= 1) continue;
                String dependent = candidates.get(skill).name;
                candidates.put(pre, new Candidate(pre, skillNames.getOrDefault(pre, "Skill " + pre), 0, 0, 1,
                        "Prerequisite for " + dependent));
                queue.add(pre);
            }
        }

        Map<Long, Integer> depth = new HashMap<>();
        for (long id : candidates.keySet()) computeDepth(id, candidates.keySet(), prerequisites, depth, new HashSet<>());

        List<Candidate> ordered = new ArrayList<>(candidates.values());
        ordered.sort(Comparator
                .comparingInt((Candidate c) -> depth.get(c.id))
                .thenComparing(Comparator.comparingInt((Candidate c) -> c.weight).reversed())
                .thenComparing(Comparator.comparingInt((Candidate c) -> c.target - c.current).reversed())
                .thenComparing(c -> c.name));

        List<RoadmapStep> steps = new ArrayList<>();
        int priority = 1;
        for (Candidate c : ordered) {
            steps.add(new RoadmapStep(c.id, c.name, priority++, c.current, c.target, c.reason));
        }
        return steps;
    }

    private static int computeDepth(long id, Set<Long> candidates, Map<Long, Set<Long>> prerequisites,
                                    Map<Long, Integer> memo, Set<Long> visiting) {
        Integer known = memo.get(id);
        if (known != null) return known;
        if (!visiting.add(id)) return 0; // cycle guard
        int d = 0;
        for (long pre : prerequisites.getOrDefault(id, Set.of())) {
            if (candidates.contains(pre)) {
                d = Math.max(d, 1 + computeDepth(pre, candidates, prerequisites, memo, visiting));
            }
        }
        visiting.remove(id);
        memo.put(id, d);
        return d;
    }

    /** True if making {@code skillId} depend on {@code prerequisiteId} would create a cycle. */
    public static boolean createsCycle(Map<Long, Set<Long>> prerequisites, long skillId, long prerequisiteId) {
        if (skillId == prerequisiteId) return true;
        Deque<Long> stack = new ArrayDeque<>(List.of(prerequisiteId));
        Set<Long> seen = new HashSet<>();
        while (!stack.isEmpty()) {
            long current = stack.pop();
            if (current == skillId) return true;
            if (!seen.add(current)) continue;
            stack.addAll(prerequisites.getOrDefault(current, Set.of()));
        }
        return false;
    }
}
