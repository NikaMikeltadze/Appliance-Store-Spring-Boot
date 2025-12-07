package com.epam.rd.autocode.assessment.appliances.exception;

public class CanNotDeleteEmployeeException extends RuntimeException {
    public CanNotDeleteEmployeeException(Long id) {
        super("Cannot delete employee with id " + id + " because they are assigned to existing orders.");
    }
}
