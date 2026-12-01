package com.address.model.dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class EmployeeDto {
   private Long id;
   private String empName;
   private String empEmail;
   private String empCode;
   private String companyName;
}
