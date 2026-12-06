package com.skillgap.model;

import jakarta.persistence.*;

@Entity
@Table(name = "skill_prerequisite", uniqueConstraints = @UniqueConstraint(columnNames = {"skill_id", "prerequisite_id"}))
public class SkillPrerequisite {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    /** the skill that depends on another one */
    @ManyToOne(optional = false)
    public Skill skill;
    /** the skill that must be learned first */
    @ManyToOne(optional = false)
    public Skill prerequisite;
}
