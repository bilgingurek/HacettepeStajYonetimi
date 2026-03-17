package com.pluribus.iwms.auth.dto.response;

import java.util.Set;

import com.pluribus.iwms.auth.domain.RoleName;

import lombok.Builder;
import lombok.Getter;


@Getter
@Builder
public class AuthResponse {

    private Long userId;
    private String email;
    private String displayName;
    private Set<RoleName> roles;
    private String token;
}