package com.epam.rd.autocode.assessment.appliances.dto.response;

import jakarta.validation.constraints.NotBlank;
import lombok.*;


@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Getter
@Setter
@NoArgsConstructor
public class ClientResponse extends UserResponse {
    @NotBlank
    private String card;

    public ClientResponse(Long id, String name, String email, String password, String card) {
        super(id, name, email, password);
        this.card = card;
    }
}
