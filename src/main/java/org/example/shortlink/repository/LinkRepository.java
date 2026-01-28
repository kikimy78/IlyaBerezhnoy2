package org.example.shortlink.repository;

import org.example.shortlink.model.Link;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class LinkRepository {
    private Map<String, Link> links = new HashMap<>();

    public void save(Link link) {
        links.put(link.getShortCode(), link);
    }

    public Optional<Link> findByShortCode(String shortCode) {
        return Optional.ofNullable(links.get(shortCode));
    }

    public void delete(String shortCode) {
        links.remove(shortCode);
    }

    public Map<String, Link> getAll() {
        return links;
    }
}