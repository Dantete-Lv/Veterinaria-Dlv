package com.patitas.ms_auth.adapters.in.web.dto;

public record RegisterRequest(
        String username,
        String password,
        String rol
) {}