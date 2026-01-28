package org.example.shortlink.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class User {
    private UUID id;
    private List<Link> links = new ArrayList<>();

    public User(UUID id) {
        this.id = id;
    }

    public void addLink(Link link) {
        links.add(link);
    }

    public List<Link> getLinks() {
        return links;
    }

    public UUID getId() {
        return id;
    }
}