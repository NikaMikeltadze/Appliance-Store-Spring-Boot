package com.epam.rd.autocode.assessment.appliances.exception;

public class ManufacturerNotFoundException extends ActionOnNonExistingEntityException {
    public ManufacturerNotFoundException(Long id, String action) {
        super("Could not " + action + " Manufacturer with id: " + id);
    }
}
