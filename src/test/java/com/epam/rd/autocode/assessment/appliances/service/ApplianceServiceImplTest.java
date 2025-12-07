package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.request.ApplianceRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ApplianceResponse;
import com.epam.rd.autocode.assessment.appliances.exception.ApplianceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.CanNotDeleteAppliance;
import com.epam.rd.autocode.assessment.appliances.mapper.ApplianceMapper;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.ApplianceServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ApplianceServiceImplTest {

    private static final long ID = 1L;
    private static final long ID2 = 2L;
    private static final String NAME = "Phone";
    private static final String MODEL = "12 a";
    private static final String ANOTHER_MODEL = "12 pro";
    private static final BigDecimal PRICE = BigDecimal.ONE;

    @Mock
    private ApplianceRepository repository;

    @Mock
    private ApplianceMapper mapper;

    @InjectMocks
    private ApplianceServiceImpl applianceService;

    private Appliance appliance(long id, String model) {
        return new Appliance(id, ApplianceServiceImplTest.NAME, Category.BIG, model, new Manufacturer(), PowerType.AC220, "char", "desc", 100, PRICE);
    }

    @Test
    void getAll() {
        final Appliance first = appliance(ID, MODEL);
        final Appliance second = appliance(ID2, ANOTHER_MODEL);
        final ApplianceResponse firstResponse = new ApplianceResponse();
        final ApplianceResponse secondResponse = new ApplianceResponse();

        when(repository.findAll()).thenReturn(List.of(first, second));
        when(mapper.toResponse(first)).thenReturn(firstResponse);
        when(mapper.toResponse(second)).thenReturn(secondResponse);

        final List<ApplianceResponse> actual = applianceService.getAll();

        assertEquals(List.of(firstResponse, secondResponse), actual);
        verify(repository).findAll();
        verify(mapper).toResponse(first);
        verify(mapper).toResponse(second);
    }

    @Test
    void getPaginated() {
        final Appliance appliance = appliance(ID, MODEL);
        final ApplianceResponse response = new ApplianceResponse();
        final PageRequest request = PageRequest.of(0, 3, Sort.by("name"));
        final Page<Appliance> page = new PageImpl<>(List.of(appliance));

        when(repository.findAll(request)).thenReturn(page);
        when(mapper.toResponse(appliance)).thenReturn(response);

        final Page<ApplianceResponse> testResult = applianceService.getPaginated(request.getPageNumber(), request.getPageSize());

        assertEquals(List.of(response), testResult.getContent());
        verify(repository).findAll(request);
        verify(mapper).toResponse(appliance);
    }

    @Test
    void getById() {
        final Appliance appliance = appliance(ID, MODEL);
        final ApplianceResponse response = new ApplianceResponse();

        when(repository.findById(ID)).thenReturn(Optional.of(appliance));
        when(mapper.toResponse(appliance)).thenReturn(response);

        final ApplianceResponse actual = applianceService.getById(ID);

        assertEquals(response, actual);
        verify(repository).findById(ID);
        verify(mapper).toResponse(appliance);
    }

    @Test
    void getByIdThrowsWhenNotExist() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertThrows(ApplianceNotFoundException.class, () -> applianceService.getById(ID));
        verify(repository).findById(ID);
        verifyNoInteractions(mapper);
    }

    @Test
    void saveAppliance() {
        final ApplianceRequest request = new ApplianceRequest(NAME, Category.BIG.name(), MODEL, ID2, PowerType.AC220.name(), "char", "desc", 100, PRICE);
        final Appliance entity = appliance(ID, MODEL);

        when(mapper.toEntity(request)).thenReturn(entity);

        applianceService.save(request);

        verify(mapper).toEntity(request);
        verify(repository).save(entity);
    }

    @Test
    void deleteAppliance() {
        when(repository.existsById(ID)).thenReturn(true);

        applianceService.delete(ID);

        verify(repository).existsById(ID);
        verify(repository).deleteById(ID);
    }

    @Test
    void deleteThrowsWhenIsInOrders() {
        when(repository.existsById(ID)).thenReturn(true);
        doThrow(new DataIntegrityViolationException("")).when(repository).deleteById(ID);

        assertThrows(CanNotDeleteAppliance.class, () -> applianceService.delete(ID));
        verify(repository).existsById(ID);
        verify(repository).deleteById(ID);
    }

    @Test
    void deleteThrowsWhenNotExist() {
        when(repository.existsById(ID)).thenReturn(false);

        assertThrows(ApplianceNotFoundException.class, () -> applianceService.delete(ID));
        verify(repository).existsById(ID);
        verify(repository, never()).deleteById(anyLong());
    }
}
