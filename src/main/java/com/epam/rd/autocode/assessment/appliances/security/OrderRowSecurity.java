package com.epam.rd.autocode.assessment.appliances.security;

import com.epam.rd.autocode.assessment.appliances.repository.OrderRowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("orderRowSecurity")
@RequiredArgsConstructor
public class OrderRowSecurity {
    private final OrderRowRepository repository;

    public boolean isOwnerOfOrderRow(Long id, String username) {
        String clientName = repository.findClientNameByOrderRowId(id);

        return clientName != null && clientName.equals(username);
    }
}