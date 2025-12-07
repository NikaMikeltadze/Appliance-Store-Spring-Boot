# Appliance store (Spring Boot)

## Description
A Spring Boot web app for an online appliance store. Users can browse products, place orders, and manage their cart. Employees handle order approvals and client management, while admins have full control over everything.

Built with Spring Security for role-based access (admin/employee/client), JPA for data persistence, and Thymeleaf for the frontend. Supports English and Georgian languages. Includes proper validation, error handling, logging, and tests.

The class diagram of the Domain model is shown in the figure below:
![img.png](img.png)


# Features

## Role-based Access

**Admin:** Full CRUD operations on all entities. Order management system with ability to approve orders and assign them
to employees.

**Employee:** Can approve/disapprove orders, manually manage orders/orderRows, view and manage only their assigned
clients.

**Client:** Can create orders, add appliances to orderRows, view order totals and approval status. Deleting an order
removes all associated orderRows. Deleting a client with existing orders is not permitted. Deleting a manufacturer with
existing orders/products is not permitted.

## Authentication & Authorization

- Role-based authorization with Spring Security (ADMIN, EMPLOYEE, CLIENT)
- Custom security expressions and method-level security
- Password hashing with BCryptPasswordEncoder
- Database-backed authorization
- Thymeleaf-Spring Security integration for conditional UI
- CSRF protection on all POST requests

## AOP Logging

- Service-layer operation logging
- Controller entry/exit point logging
- Database query logging
- Custom logging annotations

## Other Features

- **Lombok** reduces boilerplate code
- **i18n—** English and Georgian language support
- **DTOs & Model Mapping** safe object conversion with ModelMapper, Jakarta Bean Validation
- **Exception Handling—** ControllerAdvice with custom error pages
- **Testing** JUnit and Mockito
- **Pagination & Sorting**
- **Clean JPA entity relationships**
