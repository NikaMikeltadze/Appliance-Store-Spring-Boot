package com.epam.rd.autocode.assessment.appliances.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;

public class BaseController {
    @ModelAttribute
    public void addActivePage(Model model, HttpServletRequest request) {
        model.addAttribute("activeURI", request.getRequestURI());
    }
}
