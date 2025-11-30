package com.epam.rd.autocode.assessment.appliances.config;

import com.epam.rd.autocode.assessment.appliances.dto.request.ApplianceRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ApplianceResponse;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderResponse;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Order;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;
import java.util.stream.Collectors;

@Configuration
public class ModelMapperConfig {
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();

        modelMapper.typeMap(Appliance.class, ApplianceResponse.class)
                .addMappings(mapper -> mapper.map(Appliance::getId, ApplianceResponse::setId));

        modelMapper.typeMap(Order.class, OrderResponse.class)
                .addMappings(mapper ->
                        mapper.map(order -> order.getEmployee().getId(), OrderResponse::setEmployeeId));

        modelMapper.typeMap(Order.class, OrderResponse.class)
                .addMappings(mapper ->
                        mapper.map(order -> order
                                .getRows() == null ? Collections.emptySet() : order.getRows()
                                .stream()
                                .map(OrderRow::getId)
                                .collect(Collectors.toSet()), OrderResponse::setRowIds));

        modelMapper.typeMap(ApplianceRequest.class, Appliance.class)
                .addMappings(mapper -> mapper.skip(Appliance::setId));
        return modelMapper;
    }
}
