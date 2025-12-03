package com.epam.rd.autocode.assessment.appliances.exception;

public class OrderNotFoundException extends ActionOnNonExistingEntityException {
    public OrderNotFoundException(Long id, String action) {
        super("Could not " + action + " Order with id: " + id);
    }
}
