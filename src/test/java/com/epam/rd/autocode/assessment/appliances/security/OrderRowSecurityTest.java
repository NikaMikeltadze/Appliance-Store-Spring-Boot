package com.epam.rd.autocode.assessment.appliances.security;

import com.epam.rd.autocode.assessment.appliances.repository.OrderRowRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderRowSecurityTest {

    private static final long ORDER_ROW_ID = 1L;
    private static final String EMAIL = "user1@gmail.com";
    private static final String OTHER_EMAIL = "user2@gmail.com";

    @Mock
    private OrderRowRepository repository;

    @InjectMocks
    private OrderRowSecurity orderRowSecurity;

    @Test
    void isOwnerTrue() {
        when(repository.findClientNameByOrderRowId(ORDER_ROW_ID)).thenReturn(EMAIL);
        boolean result = orderRowSecurity.isOwnerOfOrderRow(ORDER_ROW_ID, EMAIL);

        assertTrue(result);
        verify(repository).findClientNameByOrderRowId(ORDER_ROW_ID);
    }

    @Test
    void isOwnerFalse() {
        when(repository.findClientNameByOrderRowId(ORDER_ROW_ID)).thenReturn(OTHER_EMAIL);
        boolean result = orderRowSecurity.isOwnerOfOrderRow(ORDER_ROW_ID, EMAIL);

        assertFalse(result);
        verify(repository).findClientNameByOrderRowId(ORDER_ROW_ID);
    }

    @Test
    void isOwnerNullFalse() {
        when(repository.findClientNameByOrderRowId(ORDER_ROW_ID)).thenReturn(null);
        boolean result = orderRowSecurity.isOwnerOfOrderRow(ORDER_ROW_ID, EMAIL);

        assertFalse(result);
        verify(repository).findClientNameByOrderRowId(ORDER_ROW_ID);
    }
}
