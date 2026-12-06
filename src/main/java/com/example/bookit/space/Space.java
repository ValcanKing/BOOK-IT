package com.example.bookit.space;

import java.time.Instant;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;

@Entity
@Table(name="space")
public class Space {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SpaceType type;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    @Size(min=0)
    private String description;

    @Column(nullable = false,columnDefinition = "boolean default true")
    private boolean active =true;

    @Column(name="created_at",nullable = false,updatable = false)
    private Instant createdAt;

    @Column(name="updated_at")
    private Instant updatedAt;

    protected Space(){}

    public Space(String name, SpaceType type, int capacity, String location, String description) {
        this.name = name;
        this.type = type;
        this.capacity = capacity;
        this. location = location;
        this.description = description;
        this.createdAt = Instant.now();
    }

    public void update(String name, SpaceType type, int capacity, String location, String description) {
        this.name = name;
        this.type = type;
        this.capacity = capacity;
        this. location = location;
        this.description = description;
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public SpaceType getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void deactivate() {
    }
}
