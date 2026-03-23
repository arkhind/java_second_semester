package com.example.todolist.service;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FavoritesServiceTest {

    private final FavoritesService service = new FavoritesService();

    @Test
    void add_remove_and_readFromSession() {
        HttpSession session = new MockHttpSession();

        service.addFavorite(1L, session);
        service.addFavorite(2L, session);

        assertEquals(Set.of(1L, 2L), service.getFavoriteTaskIds(session));

        service.removeFavorite(1L, session);
        assertEquals(Set.of(2L), service.getFavoriteTaskIds(session));

        assertEquals(1, service.getFavoriteTaskIdList(session).size());
        assertEquals(2L, service.getFavoriteTaskIdList(session).get(0));
    }
}

