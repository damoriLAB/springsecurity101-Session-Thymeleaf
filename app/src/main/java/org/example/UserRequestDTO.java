package org.example;

import java.util.Set;

import lombok.Builder;

@Builder
public record UserRequestDTO (
    String username,
    String password,
    Set<Role> roles
) {
    
}
