package com.epam.rd.autocode.assessment.appliances.exception;

public abstract class ActionOnNonExistingEntityException extends RuntimeException {
    public ActionOnNonExistingEntityException(String message) {
        super(message);
    }
}
