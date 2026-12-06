package com.skillgap.controller;

import com.skillgap.dto.Dtos.*;
import com.skillgap.service.CatalogService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CatalogController {
    private final CatalogService catalog;

    public CatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/skills")
    public List<SkillDto> skills() {
        return catalog.skills();
    }

    @GetMapping("/roles")
    public List<RoleSummaryDto> roles() {
        return catalog.roles();
    }

    @GetMapping("/roles/{id}")
    public RoleDetailDto role(@PathVariable Long id) {
        return catalog.role(id);
    }

    // ---- admin (ROLE_ADMIN only, enforced in SecurityConfig) ----
    @PostMapping("/admin/skills")
    @ResponseStatus(HttpStatus.CREATED)
    public SkillDto addSkill(@Valid @RequestBody AdminSkillRequest req) {
        return catalog.addSkill(req);
    }

    @PostMapping("/admin/roles/{roleId}/skills")
    public RequirementDto setRoleSkill(@PathVariable Long roleId, @Valid @RequestBody AdminRoleSkillRequest req) {
        return catalog.setRoleSkill(roleId, req);
    }

    @PostMapping("/admin/prerequisites")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> addPrerequisite(@Valid @RequestBody AdminPrerequisiteRequest req) {
        catalog.addPrerequisite(req);
        return Map.of("message", "Prerequisite added");
    }
}
