package com.skillgap.controller;

import com.skillgap.dto.Dtos.*;
import com.skillgap.service.AnalysisService;
import com.skillgap.service.AuthService;
import com.skillgap.service.DashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AnalysisController {
    private final AuthService auth;
    private final AnalysisService analysis;
    private final DashboardService dashboard;

    public AnalysisController(AuthService auth, AnalysisService analysis, DashboardService dashboard) {
        this.auth = auth;
        this.analysis = analysis;
        this.dashboard = dashboard;
    }

    /** Skill-gap analysis for the target role, or for any role when roleId is supplied. */
    @GetMapping("/analysis")
    public AnalysisDto analysis(Authentication a, @RequestParam(required = false) Long roleId) {
        return analysis.analyze(auth.currentUser(a), roleId);
    }

    @GetMapping("/dashboard")
    public DashboardDto dashboard(Authentication a) {
        return dashboard.dashboard(auth.currentUser(a));
    }
}
