package com.epam.rd.autocode.assessment.appliances.advice;

import com.epam.rd.autocode.assessment.appliances.exception.*;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final String MESSAGE = "message";

    @ExceptionHandler(NoHandlerFoundException.class)
    public String handleInvalidUrl(NoHandlerFoundException ex, Model model) {
        model.addAttribute("error", "Page Not Found");
        model.addAttribute("path", ex.getRequestURL());
        return "error/404";
    }

    @ExceptionHandler(ActionOnNonExistingEntityException.class)
    public String handeActionOnNonExistingEntityException(ActionOnNonExistingEntityException exception, Model model) {
        model.addAttribute(MESSAGE, exception.getMessage());
        return "error/404";
    }

    @ExceptionHandler(NonUniqueManufacturerException.class)
    public String handleManufacturerAlreadyExistsException(NonUniqueManufacturerException exception, Model model) {
        model.addAttribute(MESSAGE, exception.getMessage());
        return "error/409";
    }

    @ExceptionHandler(IllegalStateException.class)
    public String handleIllegalStateException(IllegalStateException exception, Model model) {
        model.addAttribute(MESSAGE, exception.getMessage());
        return "error/409";
    }

    @ExceptionHandler(CannotDeleteManufacturerException.class)
    public String handleCannotDeleteManufacturer(
            CannotDeleteManufacturerException ex, Model model) {

        model.addAttribute(MESSAGE, ex.getMessage());
        return "error/409";
    }

    @ExceptionHandler(CanNotDeleteEmployeeException.class)
    public String handleEmployeeDeleteError(CanNotDeleteEmployeeException ex, Model model) {
        model.addAttribute(MESSAGE, ex.getMessage());
        return "error/409";
    }

    @ExceptionHandler(CanNotDeleteAppliance.class)
    public String handleEmployeeDeleteError(CanNotDeleteAppliance ex, Model model) {
        model.addAttribute(MESSAGE, ex.getMessage());
        return "error/409";
    }


}
