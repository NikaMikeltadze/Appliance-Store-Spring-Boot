package com.epam.rd.autocode.assessment.appliances.exception;

public class CanNotDeleteAppliance extends RuntimeException {
    public CanNotDeleteAppliance(Long id) {
        super("Can Not Delete Appliance with id: " + id + "because it is used in existing orders");
    }
}
