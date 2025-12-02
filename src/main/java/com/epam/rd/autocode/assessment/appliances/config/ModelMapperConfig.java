package com.epam.rd.autocode.assessment.appliances.config;

import com.epam.rd.autocode.assessment.appliances.dto.request.ApplianceRequest;
import com.epam.rd.autocode.assessment.appliances.dto.request.EmployeeRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.ApplianceResponse;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderResponse;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderRowResponse;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();

        modelMapper.getConfiguration().setImplicitMappingEnabled(false);

        modelMapper.createTypeMap(OrderRow.class, OrderRowResponse.class)
                .addMappings(
                        mapper -> mapper.skip(OrderRowResponse::setAppliance))
                .implicitMappings();

        modelMapper.createTypeMap(EmployeeRequest.class, Employee.class)
                .addMappings(
                        mapper -> mapper.skip(Employee::setId))
                .implicitMappings();

        modelMapper.createTypeMap(ApplianceRequest.class, Appliance.class)
                .addMappings(mapper -> {
                    mapper.skip(Appliance::setId);
                    mapper.skip(Appliance::setManufacturer);
                })
                .implicitMappings();

        modelMapper.createTypeMap(Orders.class, OrderResponse.class)
                .addMappings(mapper -> {
                    mapper.map(orders -> orders.getEmployee().getName(), OrderResponse::setEmployeeName);
                    mapper.map(orders -> orders.getClient().getName(), OrderResponse::setClientName);

                    mapper.skip(OrderResponse::setOrderRows);
                    mapper.skip(OrderResponse::setAmount);
                })
                .implicitMappings();

        modelMapper.createTypeMap(Appliance.class, ApplianceResponse.class)
                .addMappings(mapper -> mapper.skip(ApplianceResponse::setManufacturer))
                .implicitMappings();


        modelMapper.getConfiguration().setImplicitMappingEnabled(true);

        return modelMapper;
    }


}
