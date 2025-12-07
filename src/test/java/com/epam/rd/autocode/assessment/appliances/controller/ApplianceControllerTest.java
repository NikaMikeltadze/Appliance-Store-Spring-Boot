package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.request.ApplianceRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ApplianceResponse;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.service.impl.ApplianceServiceImpl;
import com.epam.rd.autocode.assessment.appliances.service.impl.ManufacturerServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplianceControllerTest {

    private static final long ID = 1L;

    @Mock
    private ApplianceServiceImpl applianceService;

    @Mock
    private ManufacturerServiceImpl manufacturerService;

    @Mock
    private Model model;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private ApplianceController controller;

    @Test
    void getPaged() {
        Page<ApplianceResponse> page = new PageImpl<>(List.of(new ApplianceResponse()), PageRequest.of(0, 10), 1);
        when(applianceService.getPaginated(0, 10)).thenReturn(page);
        String view = controller.appliancesPaged(0, 10, model);

        assertEquals("appliance/appliances", view);
        verify(applianceService).getPaginated(0, 10);
        verify(model).addAttribute("appliances", page);
        verify(model).addAttribute("currPage", 0);
        verify(model).addAttribute("totalPages", page.getTotalPages());
        verify(model).addAttribute("size", 10);
    }

    @Test
    void addAppliance() {
        when(manufacturerService.getAll()).thenReturn(List.of());
        String view = controller.add(model);

        assertEquals("appliance/newAppliance", view);
        verify(model).addAttribute(eq("appliance"), any(ApplianceRequest.class));
        verify(model).addAttribute("manufacturers", List.of());
        verify(model).addAttribute("powerTypes", PowerType.values());
        verify(model).addAttribute("categories", Category.values());
    }

    @Test
    void addApplianceWithErrors() {
        ApplianceRequest request = new ApplianceRequest();
        when(bindingResult.hasErrors()).thenReturn(true);
        String view = controller.addAppliance(request, bindingResult, model);

        assertEquals("appliance/newAppliance", view);
        verify(bindingResult).hasErrors();
        verify(model).addAttribute("manufacturers", manufacturerService.getAll());
        verify(model).addAttribute("powerTypes", PowerType.values());
        verify(model).addAttribute("categories", Category.values());
        verifyNoInteractions(applianceService);
    }

    @Test
    void addApplianceSuccessful() {
        ApplianceRequest request = new ApplianceRequest();
        when(bindingResult.hasErrors()).thenReturn(false);

        String view = controller.addAppliance(request, bindingResult, model);
        assertEquals("redirect:/appliances", view);
        verify(applianceService).save(request);
    }

    @Test
    void deleteAppliance() {
        String view = controller.deleteAppliance(ID, model);
        assertEquals("redirect:/appliances", view);
        verify(applianceService).delete(ID);
    }
}
