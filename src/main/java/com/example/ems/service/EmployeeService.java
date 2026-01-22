package com.example.ems.service;

import com.example.ems.domain.Employee;
import com.example.ems.exception.ResourceNotFoundException;
import com.example.ems.messaging.EmployeeEvent;
import com.example.ems.messaging.EmployeeEventProducer;
import com.example.ems.messaging.EmployeeEventType;
import com.example.ems.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.function.Function;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmployeeEventProducer eventProducer;

    public Employee addEmployee(Employee employee) {
        Employee saved = employeeRepository.save(employee);

        EmployeeEvent event = new EmployeeEvent(
                EmployeeEventType.EMPLOYEE_ADDED,
                saved.getId(),
                saved.getEmail(),
                Instant.now()
        );
        eventProducer.send(event);

        return saved;
    }

    public Employee getEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
    }

    public Employee updateEmployee(Long id, Employee updated) {
        Employee existing = getEmployee(id);

        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setEmail(updated.getEmail());
        existing.setDepartment(updated.getDepartment());
        existing.setTitle(updated.getTitle());

        return employeeRepository.save(existing);
    }

    public void deleteEmployee(Long id) {
        Employee existing = getEmployee(id);
        employeeRepository.delete(existing);

        EmployeeEvent event = new EmployeeEvent(
                EmployeeEventType.EMPLOYEE_DELETED,
                existing.getId(),
                existing.getEmail(),
                Instant.now()
        );
        eventProducer.send(event);
    }

    public List<Employee> listEmployees(String sort, String nullsLast, String sortBy) {
        List<Employee> employees = new ArrayList<>(employeeRepository.findAll());

        boolean ascending = !"desc".equalsIgnoreCase(sort);
        boolean isNullsLast = "Y".equalsIgnoreCase(nullsLast);

        Comparator<Employee> comparator = buildComparator(sortBy, isNullsLast);
        if (!ascending) {
            comparator = comparator.reversed();
        }

        employees.sort(comparator);
        return employees;
    }

    private Comparator<Employee> buildComparator(String sortBy, boolean nullsLast) {
        Map<String, Function<Employee, String>> fields = new HashMap<>();
        fields.put("firstName", Employee::getFirstName);
        fields.put("lastName", Employee::getLastName);
        fields.put("email", Employee::getEmail);
        fields.put("department", Employee::getDepartment);
        fields.put("title", Employee::getTitle);

        String key = (sortBy == null || sortBy.isBlank()) ? "lastName" : sortBy;
        Function<Employee, String> extractor = fields.getOrDefault(key, Employee::getLastName);

        Comparator<String> stringComparator = String.CASE_INSENSITIVE_ORDER;
        Comparator<String> nullSafe = nullsLast
                ? Comparator.nullsLast(stringComparator)
                : Comparator.nullsFirst(stringComparator);

        return Comparator
                .comparing(extractor, nullSafe)
                .thenComparing(Employee::getId, Comparator.nullsLast(Comparator.naturalOrder()));
    }
}
