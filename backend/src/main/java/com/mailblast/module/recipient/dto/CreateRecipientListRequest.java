package com.mailblast.module.recipient.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateRecipientListRequest {
    @NotBlank(message = "List name is required")
    private String name;
}
