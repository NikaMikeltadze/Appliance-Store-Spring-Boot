package com.epam.rd.autocode.assessment.appliances.exception;

public class OrderRowNotFoundException extends RuntimeException {
    public OrderRowNotFoundException(Long id, String action) {
        super("Could not " + action + "on OrderRow with ID: " + id);
    }
}
