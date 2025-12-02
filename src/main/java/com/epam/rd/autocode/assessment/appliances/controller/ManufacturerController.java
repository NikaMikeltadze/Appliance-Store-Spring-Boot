package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.common.ManufacturerDTO;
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
@RequestMapping("/manufacturers")
public class ManufacturerController {
    private final ManufacturerServiceImpl manufacturerService;

    public ManufacturerController(ManufacturerServiceImpl manufacturerService) {
        this.manufacturerService = manufacturerService;
    }

    @GetMapping
    public String manufacturers(Model model) {
        model.addAttribute("manufacturers", manufacturerService.getAll());
        return "manufacture/manufacturers";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("manufacturer", new ManufacturerDTO());
        return "manufacture/newManufacturer";
    }

    @PostMapping("add-manufacturer")
    public String addManufacturer(
            @Valid @ModelAttribute("manufacturer") ManufacturerDTO manufacturerDTO,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("manufacturer", manufacturerDTO);
            return "manufacture/newManufacturer";
        }
        // if (manufacturerService.exists()) throw new specificexpression TODO Catch Exceptions ControllerAdvise
        manufacturerService.save(manufacturerDTO);
        return "redirect:/manufacturers";
    }
}
