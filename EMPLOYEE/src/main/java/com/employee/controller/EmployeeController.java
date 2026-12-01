package com.employee.controller;

import com.employee.exception.MissingParameterException;
import com.employee.model.dto.EmployeeDto;
import com.employee.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/employees")
public class EmployeeController {
    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }
    @PostMapping("/save")
    public ResponseEntity<EmployeeDto> saveEmployee(@RequestBody EmployeeDto employeeDto){
        EmployeeDto employeeDto1=employeeService.saveEmployee(employeeDto);
        return new ResponseEntity<>(employeeDto1, HttpStatus.CREATED);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<EmployeeDto> updateEmployee(@PathVariable Long id,@RequestBody EmployeeDto employeeDto){
        EmployeeDto employeeDto1=employeeService.updateEmployee(id,employeeDto);
        return new ResponseEntity<>(employeeDto1,HttpStatus.OK);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteEmployee(@PathVariable Long id){
        employeeService.deleteEmployee(id);
        return new ResponseEntity<>("employee deleted successfully",HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDto> getEmployee(@PathVariable Long id){
        EmployeeDto employeeDto=employeeService.getSingleEmployee(id);
        return new ResponseEntity<>(employeeDto,HttpStatus.OK);
    }

    @GetMapping("/all")
    public ResponseEntity<Iterable<EmployeeDto>> getAllEmployee(){
        Iterable<EmployeeDto> employeeDtos= employeeService.getAllEmployee();
        return new ResponseEntity<>(employeeDtos,HttpStatus.OK);
    }
    @GetMapping("/get-by-emp-code-and-company-name")
    public ResponseEntity<EmployeeDto> getEmployeeByEmpCodeAndCompanyName
            (@RequestParam(required = false) String empCode,
             @RequestParam(required = false) String companyName){
        List<String> missingParameters=new ArrayList<>();

        if (empCode==null || empCode.trim().isEmpty()){
            missingParameters.add("empCode");
        }
        if (companyName==null || companyName.trim().isEmpty()){
            missingParameters.add("companyName");
        }

        if (!missingParameters.isEmpty()){
            String finalMessage= missingParameters.stream().collect(Collectors.joining(","));
            throw new MissingParameterException("please provide: "+finalMessage);
        }
//        EmployeeDto response=employeeService.getEmployeeByEmpCodeAndCompanyName(empCode,companyName);
        return ResponseEntity.status(HttpStatus.OK).body(employeeService.getEmployeeByEmpCodeAndCompanyName(empCode,companyName));
    }
}
