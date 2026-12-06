package com.skillgap.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillgap.model.*;
import com.skillgap.repo.*;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Loads the curated roles / skills / prerequisites and two demo accounts on first start. */
@Component
public class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    public record SeedSkill(String name, String category, String description, String resourceTitle, String resourceUrl) {}
    public record SeedReq(String skill, int level, int weight) {}
    public record SeedRole(String name, String description, List<SeedReq> skills) {}
    public record SeedLevel(String skill, int level) {}
    public record SeedData(List<SeedSkill> skills, List<List<String>> prerequisites, List<SeedRole> roles,
                    List<SeedLevel> demoSkills, String demoTargetRole) {}

    private final SkillRepository skills;
    private final JobRoleRepository roles;
    private final RoleSkillRepository roleSkills;
    private final SkillPrerequisiteRepository prerequisites;
    private final LearningResourceRepository resources;
    private final UserRepository users;
    private final UserSkillRepository userSkills;
    private final PasswordEncoder encoder;
    private final ObjectMapper mapper;

    public DataSeeder(SkillRepository skills, JobRoleRepository roles, RoleSkillRepository roleSkills,
                      SkillPrerequisiteRepository prerequisites, LearningResourceRepository resources,
                      UserRepository users, UserSkillRepository userSkills, PasswordEncoder encoder,
                      ObjectMapper mapper) {
        this.skills = skills;
        this.roles = roles;
        this.roleSkills = roleSkills;
        this.prerequisites = prerequisites;
        this.resources = resources;
        this.users = users;
        this.userSkills = userSkills;
        this.encoder = encoder;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (skills.count() > 0) {
            return;
        }
        SeedData data;
        try (InputStream in = new ClassPathResource("seed.json").getInputStream()) {
            data = mapper.readValue(in, SeedData.class);
        }

        Map<String, Skill> byName = new HashMap<>();
        for (SeedSkill s : data.skills()) {
            Skill skill = new Skill();
            skill.name = s.name();
            skill.category = s.category();
            skill.description = s.description();
            skills.save(skill);
            byName.put(s.name(), skill);

            LearningResource res = new LearningResource();
            res.skill = skill;
            res.title = s.resourceTitle();
            res.url = s.resourceUrl();
            resources.save(res);
        }
        for (List<String> pair : data.prerequisites()) {
            SkillPrerequisite p = new SkillPrerequisite();
            p.skill = byName.get(pair.get(0));
            p.prerequisite = byName.get(pair.get(1));
            prerequisites.save(p);
        }
        Map<String, JobRole> roleByName = new HashMap<>();
        for (SeedRole r : data.roles()) {
            JobRole role = new JobRole();
            role.name = r.name();
            role.description = r.description();
            roles.save(role);
            roleByName.put(r.name(), role);
            for (SeedReq q : r.skills()) {
                RoleSkill rs = new RoleSkill();
                rs.role = role;
                rs.skill = byName.get(q.skill());
                rs.requiredLevel = q.level();
                rs.weight = q.weight();
                roleSkills.save(rs);
            }
        }

        User admin = new User();
        admin.name = "Admin";
        admin.email = "admin@skillgap.com";
        admin.passwordHash = encoder.encode("Admin@123");
        admin.role = "ADMIN";
        users.save(admin);

        User demo = new User();
        demo.name = "Demo Student";
        demo.email = "demo@skillgap.com";
        demo.passwordHash = encoder.encode("Demo@123");
        demo.targetRole = roleByName.get(data.demoTargetRole());
        users.save(demo);
        for (SeedLevel l : data.demoSkills()) {
            UserSkill us = new UserSkill();
            us.user = demo;
            us.skill = byName.get(l.skill());
            us.proficiency = l.level();
            userSkills.save(us);
        }
        log.info("Seeded {} skills, {} roles. Demo login: demo@skillgap.com / Demo@123", data.skills().size(), data.roles().size());
    }
}
