package com.skillgap.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_skill", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "skill_id"}))
public class UserSkill {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public User user;
    @ManyToOne(optional = false)
    public Skill skill;
    /** 1 = Beginner, 2 = Intermediate, 3 = Advanced */
    public int proficiency;
    public Instant updatedAt = Instant.now();
}
