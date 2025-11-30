package com.epam.rd.autocode.assessment.appliances.dto.response;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;


@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Getter
@Setter
public class ClientResponse extends UserResponse {
    @NotBlank
    private String card;
}
