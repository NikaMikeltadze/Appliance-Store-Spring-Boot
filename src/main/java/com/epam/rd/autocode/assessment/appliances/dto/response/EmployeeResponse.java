package com.epam.rd.autocode.assessment.appliances.dto.response;

import jakarta.validation.constraints.NotBlank;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Getter
@Setter
public class EmployeeResponse extends UserResponse {
    @NotBlank
    String department;
}
