package com.skillgap.controller;

import com.skillgap.dto.Dtos.*;
import com.skillgap.service.AuthService;
import com.skillgap.service.RoadmapService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roadmap")
public class RoadmapController {
    private final AuthService auth;
    private final RoadmapService roadmap;

    public RoadmapController(AuthService auth, RoadmapService roadmap) {
        this.auth = auth;
        this.roadmap = roadmap;
    }

    @GetMapping
    public RoadmapDto current(Authentication a) {
        return roadmap.current(auth.currentUser(a));
    }

    @PostMapping("/generate")
    public RoadmapDto generate(Authentication a) {
        return roadmap.generate(auth.currentUser(a));
    }

    @PatchMapping("/items/{itemId}")
    public RoadmapDto updateStatus(Authentication a, @PathVariable Long itemId, @Valid @RequestBody StatusRequest req) {
        return roadmap.updateStatus(auth.currentUser(a), itemId, req.status());
    }
}
