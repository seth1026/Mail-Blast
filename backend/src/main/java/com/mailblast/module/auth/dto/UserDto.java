package com.mailblast.module.auth.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class UserDto {
    private UUID id;
    private UUID orgId;
    private String email;
    private String name;
    private String avatarUrl;
    private String role;
}
