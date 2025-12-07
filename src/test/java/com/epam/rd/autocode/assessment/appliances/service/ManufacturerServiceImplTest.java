package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.common.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.exception.CannotDeleteManufacturerException;
import com.epam.rd.autocode.assessment.appliances.exception.ManufacturerNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.NonUniqueManufacturerException;
import com.epam.rd.autocode.assessment.appliances.mapper.ManufacturerMapper;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.ManufacturerServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManufacturerServiceImplTest {
    private static final long ID = 1L;
    private static final long ID_2 = 2L;
    private static final String NAME = "Sony";
    private static final String NAME2 = "Samsung";

    @Mock
    private ManufacturerRepository repository;

    @Mock
    private ManufacturerMapper mapper;

    @Mock
    private ApplianceRepository applianceRepository;

    @InjectMocks
    private ManufacturerServiceImpl manufacturerService;

    @Test
    void getAll() {
        final Manufacturer first = new Manufacturer(ID, NAME);
        final Manufacturer second = new Manufacturer(ID_2, NAME2);
        final ManufacturerDTO firstDto = new ManufacturerDTO();
        final ManufacturerDTO secondDto = new ManufacturerDTO();

        when(repository.findAll()).thenReturn(List.of(first, second));
        when(mapper.toDTO(first)).thenReturn(firstDto);
        when(mapper.toDTO(second)).thenReturn(secondDto);

        final List<ManufacturerDTO> actual = manufacturerService.getAll();

        assertEquals(List.of(firstDto, secondDto), actual);
        verify(repository).findAll();
        verify(mapper).toDTO(first);
        verify(mapper).toDTO(second);
    }

    @Test
    void getPaginated() {
        final Manufacturer manufacturer = new Manufacturer(ID, NAME);
        final ManufacturerDTO dto = new ManufacturerDTO();
        final PageRequest request = PageRequest.of(0, 4);
        final Page<Manufacturer> page = new PageImpl<>(List.of(manufacturer));

        when(repository.findAll(request)).thenReturn(page);
        when(mapper.toDTO(manufacturer)).thenReturn(dto);

        final Page<ManufacturerDTO> actual = manufacturerService.getPaginated(request.getPageNumber(), request.getPageSize());

        assertEquals(List.of(dto), actual.getContent());
        verify(repository).findAll(request);
        verify(mapper).toDTO(manufacturer);
    }

    @Test
    void getById() {
        final Manufacturer manufacturer = new Manufacturer(ID, NAME);
        final ManufacturerDTO dto = new ManufacturerDTO();

        when(repository.findById(ID)).thenReturn(Optional.of(manufacturer));
        when(mapper.toDTO(manufacturer)).thenReturn(dto);

        final ManufacturerDTO actual = manufacturerService.getById(ID);

        assertEquals(dto, actual);
        verify(repository).findById(ID);
        verify(mapper).toDTO(manufacturer);
    }

    @Test
    void getByIdThrowsWhenNotExists() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertThrows(ManufacturerNotFoundException.class, () -> manufacturerService.getById(ID));
        verify(repository).findById(ID);
        verifyNoInteractions(mapper);
    }

    @Test
    void saveThrowsWhenNameExists() {
        final ManufacturerDTO dto = new ManufacturerDTO();
        dto.setName(NAME);

        when(repository.existsByName(NAME)).thenReturn(true);

        assertThrows(NonUniqueManufacturerException.class, () -> manufacturerService.save(dto));
        verify(repository).existsByName(NAME);
        verify(repository, never()).save(any());
    }

    @Test
    void saveManufacturer() {
        final ManufacturerDTO dto = new ManufacturerDTO();
        dto.setName(NAME);
        final Manufacturer entity = new Manufacturer(ID, NAME);

        when(repository.existsByName(NAME)).thenReturn(false);
        when(mapper.toEntity(dto)).thenReturn(entity);

        manufacturerService.save(dto);

        verify(repository).existsByName(NAME);
        verify(mapper).toEntity(dto);
        verify(repository).save(entity);
    }

    @Test
    void deleteThrowsWhenHasAppliances() {
        when(repository.existsById(ID)).thenReturn(true);
        when(applianceRepository.existsByManufacturerId(ID)).thenReturn(true);

        assertThrows(CannotDeleteManufacturerException.class, () -> manufacturerService.delete(ID));
        verify(repository).existsById(ID);
        verify(applianceRepository).existsByManufacturerId(ID);
        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    void deleteManufacturer() {
        when(repository.existsById(ID)).thenReturn(true);
        when(applianceRepository.existsByManufacturerId(ID)).thenReturn(false);

        manufacturerService.delete(ID);

        verify(repository).existsById(ID);
        verify(applianceRepository).existsByManufacturerId(ID);
        verify(repository).deleteById(ID);
    }

    @Test
    void deleteThrowsWhenMissing() {
        when(repository.existsById(ID)).thenReturn(false);

        assertThrows(ManufacturerNotFoundException.class, () -> manufacturerService.delete(ID));
        verify(repository).existsById(ID);
        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    void existsToRepository() {
        when(repository.existsById(ID)).thenReturn(true);

        final boolean actual = manufacturerService.exists(ID);

        assertTrue(actual);
        verify(repository).existsById(ID);
    }
}
