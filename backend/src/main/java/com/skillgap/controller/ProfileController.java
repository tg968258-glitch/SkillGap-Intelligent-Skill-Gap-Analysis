package com.skillgap.controller;

import com.skillgap.dto.Dtos.*;
import com.skillgap.service.AuthService;
import com.skillgap.service.ProfileService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me")
public class ProfileController {
    private final AuthService auth;
    private final ProfileService profile;

    public ProfileController(AuthService auth, ProfileService profile) {
        this.auth = auth;
        this.profile = profile;
    }

    @GetMapping("/skills")
    public List<UserSkillDto> skills(Authentication a) {
        return profile.skills(auth.currentUser(a));
    }

    @PutMapping("/skills")
    public UserSkillDto saveSkill(Authentication a, @Valid @RequestBody UserSkillRequest req) {
        return profile.saveSkill(auth.currentUser(a), req);
    }

    @DeleteMapping("/skills/{skillId}")
    public ResponseEntity<Void> removeSkill(Authentication a, @PathVariable Long skillId) {
        profile.removeSkill(auth.currentUser(a), skillId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/target-role")
    public UserDto setTargetRole(Authentication a, @Valid @RequestBody TargetRoleRequest req) {
        return profile.setTargetRole(auth.currentUser(a), req.roleId());
    }
}
