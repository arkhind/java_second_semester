package com.example.todolist.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class FavoritesService {
    private static final String ATTR = "favoriteTaskIds";

    @SuppressWarnings("unchecked")
    public Set<Long> getFavoriteTaskIds(HttpSession session) {
        Object raw = session.getAttribute(ATTR);
        if (raw instanceof Set<?> set) return new LinkedHashSet<>((Set<Long>) set);
        return new LinkedHashSet<>();
    }

    public void saveFavoriteTaskIds(HttpSession session, Set<Long> ids) {
        session.setAttribute(ATTR, ids);
    }

    public void addFavorite(Long taskId, HttpSession session) {
        Set<Long> ids = getFavoriteTaskIds(session);
        ids.add(taskId);
        saveFavoriteTaskIds(session, ids);
    }

    public void removeFavorite(Long taskId, HttpSession session) {
        Set<Long> ids = getFavoriteTaskIds(session);
        ids.remove(taskId);
        saveFavoriteTaskIds(session, ids);
    }

    public List<Long> getFavoriteTaskIdList(HttpSession session) {
        return List.copyOf(getFavoriteTaskIds(session));
    }
}

