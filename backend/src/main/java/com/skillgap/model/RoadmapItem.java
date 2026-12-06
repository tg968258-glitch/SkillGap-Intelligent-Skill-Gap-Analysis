package com.skillgap.model;

import jakarta.persistence.*;

@Entity
@Table(name = "roadmap_item")
public class RoadmapItem {
    public enum Status { NOT_STARTED, IN_PROGRESS, COMPLETED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public Roadmap roadmap;
    @ManyToOne(optional = false)
    public Skill skill;
    public int priority;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public Status status = Status.NOT_STARTED;
    public int currentLevel;
    public int targetLevel;
    @Column(length = 300)
    public String reason;
}
