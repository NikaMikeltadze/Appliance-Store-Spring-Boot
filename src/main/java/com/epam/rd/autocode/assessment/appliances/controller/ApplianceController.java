package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.request.ApplianceRequest;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.service.impl.ApplianceServiceImpl;
import com.epam.rd.autocode.assessment.appliances.service.impl.ManufacturerServiceImpl;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/appliances")
public class ApplianceController {
    private final ApplianceServiceImpl applianceService;
    private final ManufacturerServiceImpl manufacturerService;

    public ApplianceController(ApplianceServiceImpl applianceService, ManufacturerServiceImpl service) {
        this.applianceService = applianceService;
        this.manufacturerService = service;
    }

    @GetMapping
    public String appliances(Model model) {
        model.addAttribute("appliances", applianceService.getAll());
        return "appliance/appliances";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("appliance", new ApplianceRequest());
        initFormModel(model);
        return "appliance/newAppliance";
    }


    @PostMapping("/add-appliance")
    public String addAppliance(
            @Valid
            @ModelAttribute("appliance") ApplianceRequest applianceRequest,
            BindingResult bindingResult, Model model
    ) {
        if (bindingResult.hasErrors()) {
            initFormModel(model);
            return "appliance/newAppliance";
        }

        applianceService.save(applianceRequest);

        return "redirect:../appliances";
    }

    private void initFormModel(Model model) {
        model.addAttribute("manufacturers", manufacturerService.getAll());
        model.addAttribute("powerTypes", PowerType.values());
        model.addAttribute("categories", Category.values());
    }
}

