package com.mailblast.module.recipient.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateRecipientListRequest {
    @NotBlank(message = "Name cannot be blank")
    private String name;
}
