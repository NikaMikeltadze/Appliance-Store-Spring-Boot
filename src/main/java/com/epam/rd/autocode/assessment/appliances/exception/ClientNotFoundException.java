package com.epam.rd.autocode.assessment.appliances.exception;

public class ClientNotFoundException extends ActionOnNonExistingEntityException {
    public ClientNotFoundException(Long id, String action) {
        super("Could not " + action + " Client with id: " + id);
    }
}
