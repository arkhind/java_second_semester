package com.example.todolist.controller;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = PreferencesController.class)
class PreferencesControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void get_withoutCookie_setsDefaultCookieAndReturns200() throws Exception {
        mvc.perform(get("/api/preferences/view"))
                .andExpect(status().isOk())
                .andExpect(content().string("detailed"))
                .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("viewPreference=detailed")));
    }

    @Test
    void get_withCookie_returnsValue() throws Exception {
        mvc.perform(get("/api/preferences/view").cookie(new Cookie("viewPreference", "compact")))
                .andExpect(status().isOk())
                .andExpect(content().string("compact"));
    }

    @Test
    void post_validMode_setsCookieAndReturns200() throws Exception {
        mvc.perform(post("/api/preferences/view").param("mode", "compact"))
                .andExpect(status().isOk())
                .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("viewPreference=compact")));
    }

    @Test
    void post_invalidMode_returns400() throws Exception {
        mvc.perform(post("/api/preferences/view").param("mode", "nope"))
                .andExpect(status().isBadRequest());
    }
}

