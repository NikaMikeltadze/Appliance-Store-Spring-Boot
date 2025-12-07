package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.common.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.service.impl.ManufacturerServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/manufacturers")
@RequiredArgsConstructor
public class ManufacturerController extends BaseController {
    private final ManufacturerServiceImpl manufacturerService;

    @GetMapping
    public String manufacturers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        Page<ManufacturerDTO> manufacturers = manufacturerService.getPaginated(page, size);
        model.addAttribute("manufacturers", manufacturers);
        model.addAttribute("currPage", page);
        model.addAttribute("totalPages", manufacturers.getTotalPages());
        model.addAttribute("size", size);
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
        manufacturerService.save(manufacturerDTO);
        return "redirect:/manufacturers";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        manufacturerService.delete(id);
        return "redirect:/manufacturers";
    }
}
