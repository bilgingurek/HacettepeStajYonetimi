package com.pluribus.iwms.auth.mapper;

import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.dto.response.AuthResponse;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class UserMapper {

    public AuthResponse toAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .displayName(buildDisplayName(user))
                .roles(extractRoleNames(user))
                .token(token)
                .build();
    }

    public String toRolesString(User user) {
        return extractRoleNames(user).stream()
                .map(RoleName::name)
                .collect(Collectors.joining(","));
    }

    private Set<RoleName> extractRoleNames(User user) {
        return user.getUserRoles().stream()
                .map(ur -> ur.getRole().getName())
                .collect(Collectors.toSet());
    }

    private String buildDisplayName(User user) {
        return user.getFirstName() + " " + user.getLastName();
    }
}