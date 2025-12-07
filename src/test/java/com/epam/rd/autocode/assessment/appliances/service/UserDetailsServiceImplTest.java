package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.UserDetailsServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    private static final String CLIENT_EMAIL = "client1@gmail.com";
    private static final String EMPLOYEE_EMAIL = "employee1@gmail.com";
    private static final String ADMIN_EMAIL = "admin@gmail.com";
    private static final String PASSWORD = "111";

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void loadClient() {
        final Client client = new Client(1L, "Name", CLIENT_EMAIL, PASSWORD, "card");

        when(clientRepository.findByEmail(CLIENT_EMAIL)).thenReturn(Optional.of(client));

        final UserDetails userDetails = userDetailsService.loadUserByUsername(CLIENT_EMAIL);

        assertEquals(CLIENT_EMAIL, userDetails.getUsername());
        assertEquals(PASSWORD, userDetails.getPassword());
        assertTrue(hasAuthority(userDetails, "ROLE_CLIENT"));
    }

    @Test
    void loadAdmin() {
        final Employee employee = new Employee(1L, "Emp", ADMIN_EMAIL, PASSWORD, "dept");

        when(clientRepository.findByEmail(ADMIN_EMAIL)).thenReturn(Optional.empty());
        when(employeeRepository.findByEmail(ADMIN_EMAIL)).thenReturn(Optional.of(employee));

        final UserDetails userDetails = userDetailsService.loadUserByUsername(ADMIN_EMAIL);

        assertEquals(ADMIN_EMAIL, userDetails.getUsername());
        assertTrue(hasAuthority(userDetails, "ROLE_ADMIN"));
    }

    @Test
    void loadEmployee() {
        final Employee employee = new Employee(1L, "Emp", EMPLOYEE_EMAIL, PASSWORD, "dept");

        when(clientRepository.findByEmail(EMPLOYEE_EMAIL)).thenReturn(Optional.empty());
        when(employeeRepository.findByEmail(EMPLOYEE_EMAIL)).thenReturn(Optional.of(employee));

        final UserDetails userDetails = userDetailsService.loadUserByUsername(EMPLOYEE_EMAIL);

        assertEquals(EMPLOYEE_EMAIL, userDetails.getUsername());
        assertTrue(hasAuthority(userDetails, "ROLE_EMPLOYEE"));
    }

    @Test
    void loadUserThrowsWhenNotExists() {
        when(clientRepository.findByEmail(EMPLOYEE_EMAIL)).thenReturn(Optional.empty());
        when(employeeRepository.findByEmail(EMPLOYEE_EMAIL)).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> userDetailsService.loadUserByUsername(EMPLOYEE_EMAIL));
    }

    private boolean hasAuthority(UserDetails details, String authority) {
        return details.getAuthorities().stream().map(GrantedAuthority::getAuthority).anyMatch(authority::equals);
    }
}
