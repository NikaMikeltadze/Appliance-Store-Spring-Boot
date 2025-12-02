package com.epam.rd.autocode.assessment.appliances.dto.response;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Getter
@Setter
@NoArgsConstructor
public class EmployeeResponse extends UserResponse {
    String department;

    public EmployeeResponse(Long id, String name, String email, String department) {
        super(id, name, email);
        this.department = department;
    }
}
