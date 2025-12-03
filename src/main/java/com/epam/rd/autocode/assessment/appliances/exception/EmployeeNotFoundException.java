package com.epam.rd.autocode.assessment.appliances.exception;

public class EmployeeNotFoundException extends ActionOnNonExistingEntityException {
    public EmployeeNotFoundException(Long id, String action) {
        super("Could not " + action + " Employee with id: " + id);
    }
}
