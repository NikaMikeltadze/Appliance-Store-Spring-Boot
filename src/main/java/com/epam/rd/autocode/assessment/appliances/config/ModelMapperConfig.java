package com.epam.rd.autocode.assessment.appliances.config;

import com.epam.rd.autocode.assessment.appliances.dto.response.OrderResponse;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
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

        modelMapper.typeMap(Orders.class, OrderResponse.class)
                .addMappings(mapper ->
                        mapper.map(order -> order.getEmployee().getId(), OrderResponse::setEmployeeId));

        modelMapper.typeMap(Orders.class, OrderResponse.class)
                .addMappings(mapper ->
                        mapper.map(order -> order
                                .getOrderRowSet() == null ? Collections.emptySet() : order.getOrderRowSet()
                                .stream()
                                .map(OrderRow::getId)
                                .collect(Collectors.toSet()), OrderResponse::setRowIds));

        modelMapper.typeMap(Orders.class, OrderResponse.class)
                .addMappings(mapper ->
                        mapper.skip(OrderResponse::setRowIds));
        return modelMapper;
    }
}
