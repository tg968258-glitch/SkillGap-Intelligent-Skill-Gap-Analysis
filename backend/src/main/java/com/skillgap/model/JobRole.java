package com.skillgap.model;

import jakarta.persistence.*;

@Entity
@Table(name = "job_role")
public class JobRole {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, unique = true, length = 100)
    public String name;
    @Column(length = 1000)
    public String description;
}
