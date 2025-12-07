package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.request.OrderRowRequest;
import com.epam.rd.autocode.assessment.appliances.dto.response.OrderRowResponse;
import com.epam.rd.autocode.assessment.appliances.exception.ApplianceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderRowMapper {
    private final ModelMapper modelMapper;
    private final ApplianceMapper applianceMapper;
    private final ApplianceRepository applianceRepository;

    public OrderRow toEntity(OrderRowRequest orderRowRequest) {
        OrderRow orderRow1 = new OrderRow();
        orderRow1.setAmount(orderRowRequest.getAmount());
        orderRow1.setNumber(orderRowRequest.getNumber());
        orderRow1.setAppliance(applianceRepository.findById(orderRowRequest.getApplianceId()).orElseThrow(() -> new ApplianceNotFoundException(orderRowRequest.getApplianceId(), "find")));
        return orderRow1;
    }

    public OrderRowResponse toResponse(OrderRow orderRow, Long orderId) {
        OrderRowResponse orderRowResponse = modelMapper.map(orderRow, OrderRowResponse.class);
        orderRowResponse.setAppliance(applianceMapper.toResponse(orderRow.getAppliance()));
        orderRowResponse.setOrderId(orderId);

        return orderRowResponse;
    }
}
