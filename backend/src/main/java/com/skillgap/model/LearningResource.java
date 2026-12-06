package com.skillgap.model;

import jakarta.persistence.*;

@Entity
@Table(name = "learning_resource")
public class LearningResource {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public Skill skill;
    @Column(nullable = false)
    public String title;
    @Column(nullable = false, length = 500)
    public String url;
}
