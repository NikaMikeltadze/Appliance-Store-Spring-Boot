package com.epam.rd.autocode.assessment.appliances.exception;


public class NonUniqueManufacturerException extends ActionOnNonExistingEntityException {
    public NonUniqueManufacturerException(String name) {
        super("Manufacturer with name " + name + " already exists");
    }
}
