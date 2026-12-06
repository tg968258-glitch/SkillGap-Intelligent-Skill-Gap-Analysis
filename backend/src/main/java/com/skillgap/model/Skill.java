package com.skillgap.model;

import jakarta.persistence.*;

@Entity
@Table(name = "skill")
public class Skill {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, unique = true, length = 100)
    public String name;
    @Column(nullable = false, length = 50)
    public String category;
    @Column(length = 500)
    public String description;
}
