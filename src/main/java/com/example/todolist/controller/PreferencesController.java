package com.example.todolist.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/preferences")
public class PreferencesController {
    private static final String COOKIE = "viewPreference";

    @GetMapping("/view")
    @Operation(summary = "Get view preference")
    @ApiResponse(responseCode = "200", description = "Preference returned")
    public ResponseEntity<String> view(@CookieValue(value = COOKIE, required = false) String viewPreference,
                                         HttpServletResponse response,
                                         HttpSession session) {
        if (viewPreference == null) {
            viewPreference = "detailed";
            addCookie(response, viewPreference);
        }
        session.setAttribute(COOKIE, viewPreference);
        return ResponseEntity.ok(viewPreference);
    }

    @PostMapping("/view")
    @Operation(summary = "Set view preference")
    @ApiResponse(responseCode = "200", description = "Preference set")
    @ApiResponse(responseCode = "400", description = "Invalid mode")
    public ResponseEntity<Void> setView(@RequestParam String mode,
                                          HttpServletResponse response,
                                          HttpSession session) {
        if (!"compact".equals(mode) && !"detailed".equals(mode)) return ResponseEntity.badRequest().build();
        addCookie(response, mode);
        session.setAttribute(COOKIE, mode);
        return ResponseEntity.ok().build();
    }

    private void addCookie(HttpServletResponse response, String value) {
        Cookie cookie = new Cookie(COOKIE, value);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24 * 365);
        response.addCookie(cookie);
    }
}

