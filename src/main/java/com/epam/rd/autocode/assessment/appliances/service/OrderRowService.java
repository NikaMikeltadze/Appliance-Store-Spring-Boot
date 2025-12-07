package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.response.OrderRowResponse;
import org.springframework.data.domain.Page;

public interface OrderRowService {
    Page<OrderRowResponse> getByOrderId(Long id, int page, int size);

    void delete(Long id, Long orderRowId);
}
