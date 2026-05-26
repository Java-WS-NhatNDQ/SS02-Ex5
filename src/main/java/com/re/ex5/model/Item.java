package com.re.ex5.model;

import java.time.Instant;

public class Item {
    private Long id;
    private String name;
    private boolean granted;
    private Instant createdAt;

    public Item() {
    }

    public Item(Long id, String name) {
        this.id = id;
        this.name = name;
        this.granted = false;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isGranted() {
        return granted;
    }

    public void setGranted(boolean granted) {
        this.granted = granted;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}

