package com.skillgap.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "app_user")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, length = 100)
    public String name;
    @Column(nullable = false, unique = true)
    public String email;
    @Column(nullable = false)
    public String passwordHash;
    @Column(nullable = false, length = 20)
    public String role = "USER";
    @ManyToOne
    public JobRole targetRole;
    public Instant createdAt = Instant.now();
}
