package com.skillgap.engine;

import static org.junit.jupiter.api.Assertions.*;

import com.skillgap.engine.SkillGapEngine.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class SkillGapEngineTest {

    private final List<Requirement> reqs = List.of(
            new Requirement(1, "Java", 3, 5),
            new Requirement(2, "Spring Boot", 3, 5),
            new Requirement(3, "REST APIs", 3, 4),
            new Requirement(4, "SQL", 2, 4),
            new Requirement(5, "Docker", 2, 2));

    @Test
    void documentExampleGivesExpectedScoreAndClassification() {
        Analysis a = SkillGapEngine.analyze(reqs, Map.of(1L, 3, 2L, 1, 4L, 2));
        assertEquals(53.3, a.matchPercent(), 0.001);
        assertEquals(Status.MATCHED, a.results().get(0).status());
        assertEquals(Status.WEAK, a.results().get(1).status());
        assertEquals(Status.MISSING, a.results().get(2).status());
        assertEquals(Status.MATCHED, a.results().get(3).status());
        assertEquals(Status.MISSING, a.results().get(4).status());
    }

    @Test
    void fullProfileGivesHundredPercentAndNoRoadmap() {
        Map<Long, Integer> levels = Map.of(1L, 3, 2L, 3, 3L, 3, 4L, 3, 5L, 3);
        Analysis a = SkillGapEngine.analyze(reqs, levels);
        assertEquals(100.0, a.matchPercent(), 0.001);
        assertTrue(SkillGapEngine.buildRoadmap(a, levels, Map.of(), Map.of()).isEmpty());
    }

    @Test
    void emptyProfileGivesZeroPercent() {
        assertEquals(0.0, SkillGapEngine.analyze(reqs, Map.of()).matchPercent(), 0.001);
    }

    @Test
    void roadmapPutsPrerequisitesFirstAndAddsUnmetOnes() {
        Map<Long, Integer> levels = Map.of(4L, 2);
        Analysis a = SkillGapEngine.analyze(reqs, levels);
        // Spring Boot(2) needs Java(1); REST APIs(3) needs HTTP(9, not in role); Docker(5) needs Linux(8)
        Map<Long, Set<Long>> pre = Map.of(2L, Set.of(1L), 3L, Set.of(9L), 5L, Set.of(8L));
        Map<Long, String> names = Map.of(9L, "HTTP", 8L, "Linux");
        List<RoadmapStep> steps = SkillGapEngine.buildRoadmap(a, levels, pre, names);
        List<Long> order = steps.stream().map(RoadmapStep::skillId).toList();
        assertTrue(order.indexOf(1L) < order.indexOf(2L));
        assertTrue(order.indexOf(9L) < order.indexOf(3L));
        assertTrue(order.indexOf(8L) < order.indexOf(5L));
        assertEquals(6, order.size());
    }

    @Test
    void cycleDetection() {
        Map<Long, Set<Long>> pre = Map.of(2L, Set.of(1L), 3L, Set.of(2L));
        assertTrue(SkillGapEngine.createsCycle(pre, 1L, 3L));
        assertTrue(SkillGapEngine.createsCycle(pre, 1L, 1L));
        assertFalse(SkillGapEngine.createsCycle(pre, 3L, 1L));
    }
}
