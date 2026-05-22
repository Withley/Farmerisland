package com.farmerisland.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private String avatarUrl;
    private String locale;
    private String theme;
    private Set<String> roles;
    private Long farmerId;
    private boolean active;
    private boolean banned;
    private boolean suspended;
}
