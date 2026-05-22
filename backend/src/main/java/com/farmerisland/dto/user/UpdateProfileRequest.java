package com.farmerisland.dto.user;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest {
    @Size(max = 100)
    private String firstName;

    @Size(max = 100)
    private String lastName;

    @Size(max = 30)
    private String phone;

    @Size(max = 10)
    private String locale;

    @Size(max = 20)
    private String theme;

    private String avatarUrl;
}
