package com.skillgap.model;

import jakarta.persistence.*;

@Entity
@Table(name = "role_skill", uniqueConstraints = @UniqueConstraint(columnNames = {"role_id", "skill_id"}))
public class RoleSkill {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public JobRole role;
    @ManyToOne(optional = false)
    public Skill skill;
    /** 1 = Beginner, 2 = Intermediate, 3 = Advanced */
    public int requiredLevel;
    /** importance 1..5 */
    public int weight;
}
