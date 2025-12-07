package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.request.ApplianceRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ApplianceResponse;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.service.impl.ApplianceServiceImpl;
import com.epam.rd.autocode.assessment.appliances.service.impl.ManufacturerServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/appliances")
@RequiredArgsConstructor
public class ApplianceController extends BaseController {
    private final ApplianceServiceImpl applianceService;
    private final ManufacturerServiceImpl manufacturerService;


    @GetMapping
    public String appliancesPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        Page<ApplianceResponse> appliances = applianceService.getPaginated(page, size);

        model.addAttribute("appliances", applianceService.getPaginated(page, size));
        model.addAttribute("currPage", page);
        model.addAttribute("totalPages", appliances.getTotalPages());
        model.addAttribute("size", size);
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

        return "redirect:/appliances";
    }

    @PostMapping("/delete/{id}")
    public String deleteAppliance(@PathVariable Long id, Model model) {
        applianceService.delete(id);
        return "redirect:/appliances";
    }

    private void initFormModel(Model model) {
        model.addAttribute("manufacturers", manufacturerService.getAll());
        model.addAttribute("powerTypes", PowerType.values());
        model.addAttribute("categories", Category.values());
    }
}

