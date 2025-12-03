package com.epam.rd.autocode.assessment.appliances.exception;

public class ApplianceNotFoundException extends ActionOnNonExistingEntityException {
    public ApplianceNotFoundException(Long id, String action) {
        super("Could not " + action + " Appliance with id: " + id);
    }
}
