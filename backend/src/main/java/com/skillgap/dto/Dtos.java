package com.skillgap.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;

public final class Dtos {
    private Dtos() {}

    // ---- auth ----
    public record RegisterRequest(
            @NotBlank(message = "Name is required") @Size(max = 100) String name,
            @NotBlank(message = "Email is required") @Email(message = "Enter a valid email") String email,
            @NotBlank(message = "Password is required") @Size(min = 6, max = 100, message = "Password must be at least 6 characters") String password) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required") @Email(message = "Enter a valid email") String email,
            @NotBlank(message = "Password is required") String password) {}

    public record UserDto(Long id, String name, String email, String role, Long targetRoleId, String targetRoleName) {}

    public record AuthResponse(String token, UserDto user) {}

    // ---- catalogue ----
    public record SkillDto(Long id, String name, String category, String description) {}

    public record RoleSummaryDto(Long id, String name, String description, int skillCount) {}

    public record RequirementDto(Long skillId, String skillName, String category, int requiredLevel, int weight) {}

    public record RoleDetailDto(Long id, String name, String description, List<RequirementDto> requirements) {}

    // ---- user profile ----
    public record UserSkillDto(Long skillId, String name, String category, int proficiency) {}

    public record UserSkillRequest(
            @NotNull(message = "Skill is required") Long skillId,
            @NotNull(message = "Proficiency is required") @Min(value = 1, message = "Proficiency must be 1-3") @Max(value = 3, message = "Proficiency must be 1-3") Integer proficiency) {}

    public record TargetRoleRequest(@NotNull(message = "Role is required") Long roleId) {}

    // ---- analysis ----
    public record SkillResultDto(Long skillId, String skillName, String category, int requiredLevel, int userLevel,
                                 int weight, String status, double contribution) {}

    public record AnalysisDto(Long roleId, String roleName, String roleDescription, double matchPercent,
                              int matched, int weak, int missing, List<SkillResultDto> results) {}

    // ---- roadmap ----
    public record ResourceDto(String title, String url) {}

    public record RoadmapItemDto(Long id, int priority, Long skillId, String skillName, String category, String status,
                                 int currentLevel, int targetLevel, String reason, List<ResourceDto> resources) {}

    public record RoadmapDto(Long id, Long roleId, String roleName, Instant createdAt, int total, int completed,
                             double progressPercent, List<RoadmapItemDto> items) {}

    public record StatusRequest(@NotBlank(message = "Status is required") String status) {}

    // ---- dashboard ----
    public record CategoryReadinessDto(String category, double percent) {}

    public record DashboardDto(String userName, Long targetRoleId, String targetRoleName, double matchPercent,
                               int matched, int weak, int missing, int skillsKnown,
                               int roadmapTotal, int roadmapCompleted, int roadmapInProgress, double roadmapProgress,
                               List<CategoryReadinessDto> categories, List<RoadmapItemDto> nextSteps) {}

    // ---- admin ----
    public record AdminSkillRequest(@NotBlank String name, @NotBlank String category, String description) {}

    public record AdminRoleSkillRequest(
            @NotNull Long skillId,
            @NotNull @Min(1) @Max(3) Integer requiredLevel,
            @NotNull @Min(1) @Max(5) Integer weight) {}

    public record AdminPrerequisiteRequest(@NotNull Long skillId, @NotNull Long prerequisiteId) {}
}
