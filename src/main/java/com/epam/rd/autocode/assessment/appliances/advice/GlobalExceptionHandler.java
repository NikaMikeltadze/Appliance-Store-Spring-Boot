package com.epam.rd.autocode.assessment.appliances.advice;

import com.epam.rd.autocode.assessment.appliances.exception.NonUniqueManufacturerException;
import com.epam.rd.autocode.assessment.appliances.exception.ActionOnNonExistingEntityException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NoHandlerFoundException.class)
    public String handleInvalidUrl(NoHandlerFoundException ex, Model model) {
        model.addAttribute("error", "Page Not Found");
        model.addAttribute("path", ex.getRequestURL());
        return "error/404";
    }

    @ExceptionHandler(ActionOnNonExistingEntityException.class)
    public String handeActionOnNonExistingEntityException(ActionOnNonExistingEntityException exception, Model model) {
        model.addAttribute("message", exception.getMessage());
        return "error/404";
    }

    @ExceptionHandler(NonUniqueManufacturerException.class)
    public String handleManufacturerAlreadyExistsException(NonUniqueManufacturerException exception, Model model) {
        model.addAttribute("message", exception.getMessage());
        return "error/409";
    }

    @ExceptionHandler(IllegalStateException.class)
    public String handleIllegalStateException(IllegalStateException exception, Model model) {
        model.addAttribute("message", exception.getMessage());
        return "error/409";
    }


}
