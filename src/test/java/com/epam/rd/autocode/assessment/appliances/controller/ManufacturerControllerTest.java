package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.common.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.service.impl.ManufacturerServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManufacturerControllerTest {

    private static final long ID = 1L;

    @Mock
    private ManufacturerServiceImpl manufacturerService;

    @Mock
    private Model model;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private ManufacturerController controller;

    @Test
    void manufacturersPaged() {
        Page<ManufacturerDTO> page = new PageImpl<>(List.of(new ManufacturerDTO()));
        when(manufacturerService.getPaginated(0, 10)).thenReturn(page);
        String view = controller.manufacturers(0, 10, model);

        assertEquals("manufacture/manufacturers", view);
        verify(manufacturerService).getPaginated(0, 10);
        verify(model).addAttribute("manufacturers", page);
        verify(model).addAttribute("currPage", 0);
        verify(model).addAttribute("totalPages", page.getTotalPages());
        verify(model).addAttribute("size", 10);
    }

    @Test
    void addManufacturer() {
        String view = controller.add(model);
        assertEquals("manufacture/newManufacturer", view);
        verify(model).addAttribute(eq("manufacturer"), any(ManufacturerDTO.class));
    }

    @Test
    void addManufacturerWithError() {
        ManufacturerDTO dto = new ManufacturerDTO();
        when(bindingResult.hasErrors()).thenReturn(true);
        String view = controller.addManufacturer(dto, bindingResult, model);

        assertEquals("manufacture/newManufacturer", view);
        verify(bindingResult).hasErrors();
        verify(model).addAttribute("manufacturer", dto);
        verifyNoInteractions(manufacturerService);
    }

    @Test
    void addManufacturerSuccess() {
        ManufacturerDTO dto = new ManufacturerDTO();
        when(bindingResult.hasErrors()).thenReturn(false);
        String view = controller.addManufacturer(dto, bindingResult, model);

        assertEquals("redirect:/manufacturers", view);
        verify(manufacturerService).save(dto);
    }

    @Test
    void delete() {
        String view = controller.delete(ID);
        assertEquals("redirect:/manufacturers", view);
        verify(manufacturerService).delete(ID);
    }
}
