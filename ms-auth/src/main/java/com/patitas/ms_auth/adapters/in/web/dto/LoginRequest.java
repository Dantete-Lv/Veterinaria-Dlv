package com.patitas.ms_auth.adapters.in.web.dto;

public record LoginRequest(
        String username,
        String password
) {}