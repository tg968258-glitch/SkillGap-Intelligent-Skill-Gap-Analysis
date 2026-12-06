package com.skillgap.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "roadmap")
public class Roadmap {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    public User user;
    @ManyToOne(optional = false)
    public JobRole role;
    public Instant createdAt = Instant.now();
    @OneToMany(mappedBy = "roadmap", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("priority ASC")
    public List<RoadmapItem> items = new ArrayList<>();
}
