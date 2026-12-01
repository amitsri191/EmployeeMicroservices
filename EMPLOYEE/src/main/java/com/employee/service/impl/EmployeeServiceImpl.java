package com.employee.service.impl;

import com.employee.client.AddressClient;
import com.employee.exception.BadRequestException;
import com.employee.exception.ResourceNotFoundException;
import com.employee.model.dto.AddressDto;
import com.employee.model.dto.EmployeeDto;
import com.employee.model.entity.Employee;
import com.employee.repository.EmployeeRepository;
import com.employee.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;
    private final AddressClient addressClient;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, ModelMapper modelMapper, AddressClient addressClient) {
        this.employeeRepository = employeeRepository;
        this.modelMapper = modelMapper;
        this.addressClient = addressClient;
    }

    @Override
    public EmployeeDto saveEmployee(EmployeeDto employeeDto) {
        if (employeeDto.getId()!=null){
            throw new BadRequestException("Employee already exist:");
        }
        Employee employee=new Employee();
        employee.setEmpName(employeeDto.getEmpName());
        employee.setEmpEmail(employeeDto.getEmpEmail());
        employee.setEmpCode(employeeDto.getEmpCode());
        employee.setCompanyName(employeeDto.getCompanyName());
         Employee savedEmployee=employeeRepository.save(employee);
        return modelMapper.map(savedEmployee,EmployeeDto.class);
    }

    @Override
    public EmployeeDto updateEmployee(Long id, EmployeeDto employeeDto) {
        if (id==null){
            throw new BadRequestException("please provide employee id");
        }
        if (!Objects.equals(id,employeeDto.getId())){
            throw new RuntimeException("id mismatch");
        }
        employeeRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("employee not found: "+id));
        Employee employee=new Employee();
        employee.setEmpName(employeeDto.getEmpName());
        employee.setEmpEmail(employeeDto.getEmpEmail());
        employee.setEmpCode(employeeDto.getEmpCode());
        employee.setCompanyName(employeeDto.getCompanyName());
        Employee savedEmployee=employeeRepository.save(employee);
        return modelMapper.map(savedEmployee,EmployeeDto.class);
    }

    @Override
    public void deleteEmployee(Long id) {
    Employee employee=employeeRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Employee not found: "+id));
    employeeRepository.delete(employee);
    }

    @Override
    public EmployeeDto getSingleEmployee(Long id) {
        Employee employee=employeeRepository.findById(id).orElseThrow(
                ()->new ResourceNotFoundException("Employee not found with id:  "+id));
        List<AddressDto> addressDtos=new ArrayList<>();
        EmployeeDto dto=modelMapper.map(employee,EmployeeDto.class);
        try{
            addressDtos=addressClient.getAddressByEmpId(employee.getId());
        }catch (Exception e){
            log.error("Address not found with employee id: {}",employee.getId());
        }
        if (addressDtos.isEmpty()){
            log.info("No address found");
        }
        dto.setAddressDto(addressDtos);
        return dto;
    }

    @Override
    public List<EmployeeDto> getAllEmployee() {
        List<Employee> employees=employeeRepository.findAll();
        if (employees.isEmpty()) throw new ResourceNotFoundException("no employees found");
        List<EmployeeDto> employeeDtos=employees.stream().map(emp->
                modelMapper.map(emp,EmployeeDto.class)).toList();
        List<EmployeeDto> response=new ArrayList<>();
        for(EmployeeDto employee:employeeDtos){
                List<AddressDto> addressDtos=new ArrayList<>();
                try{
                    addressDtos=addressClient.getAddressByEmpId(employee.getId());
                    employee.setAddressDto(addressDtos);
                }catch (Exception e){
                    log.error("Address not found with employee id: {}",employee.getId());
                }
                response.add(employee);
        }
        return response;
    }

    @Override
    public EmployeeDto getEmployeeByEmpCodeAndCompanyName(String empCode, String companyName) {
         Employee employee=employeeRepository.findByEmpCodeAndCompanyName(empCode,companyName).orElseThrow(()-> new ResourceNotFoundException("employee not found with empCode: "+ empCode+ " and companyName: "+companyName));
         return modelMapper.map(employee,EmployeeDto.class);

    }
}
