package com.address.service.impl;

import com.address.client.EmployeeClient;
import com.address.exception.ResourceNotFoundException;
import com.address.model.dto.AddressDto;
import com.address.model.dto.AddressRequest;
import com.address.model.dto.AddressRequestDto;
import com.address.model.dto.EmployeeDto;
import com.address.model.entity.Address;
import com.address.repository.AddressRepository;
import com.address.service.AddressService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class AddressServiceImpl implements AddressService {
    private final AddressRepository addressRepository;
    private final ModelMapper modelMapper;
    private final EmployeeClient employeeClient;


    public AddressServiceImpl(AddressRepository addressRepository, ModelMapper modelMapper, EmployeeClient employeeClient) {
        this.addressRepository = addressRepository;
        this.modelMapper = modelMapper;
        this.employeeClient = employeeClient;
    }



    @Override
    public List<AddressDto> saveAddress(AddressRequest addressRequest) {
         employeeClient.getSingleEmployee(addressRequest.getEmpId());
         List<Address> listToSave=this.saveOrUpdateAddressRequest(addressRequest);
        List<Address> savedAddress=addressRepository.saveAll(listToSave);
        return savedAddress.stream().map(
                address->
                        modelMapper.map(address,AddressDto.class)).toList();
    }

    @Override
    public List<AddressDto> updateAddress(AddressRequest addressRequest) {
        List<Address> addressByEmpId=addressRepository.findByEmpId(addressRequest.getEmpId());
        if(addressByEmpId.isEmpty()){
            log.info("No address found for employee id {}",addressRequest.getEmpId());
            log.info("Creating new address for employee id {}",addressRequest.getEmpId());
        }
        List<Address> listToUpdate=this.saveOrUpdateAddressRequest(addressRequest);
        List<Long> upcomingNonNullIds=listToUpdate.stream().map(Address::getId).filter(Objects::nonNull).toList();
        List<Long> existingIds=addressByEmpId.stream().map(Address::getId).toList();
        List<Long> idsToDelete=existingIds.stream().filter(id->!upcomingNonNullIds.contains(id)).toList();
        if (!idsToDelete.isEmpty()){
            addressRepository.deleteAllById(idsToDelete);
        }
        List<Address> updateAddress=addressRepository.saveAll(listToUpdate);
        return updateAddress.stream().map(element -> modelMapper.map(element, AddressDto.class)).toList();
    }

    @Override
    public AddressDto getSingleAddress(Long id) {
        Address address=addressRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Address not found with Id"+id));
        return modelMapper.map(address,AddressDto.class);
    }

    @Override
    public void deleteAddress(Long id) {
        Address address=addressRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Address not found With Id"+id));
        addressRepository.delete(address);
    }

    @Override
    public List<AddressDto> getAllAddress() {
        List<Address> all=addressRepository.findAll();
        if (all.isEmpty()){
            throw new ResourceNotFoundException("No address found");
        }
        return all.stream().map(address->modelMapper.map(address,AddressDto.class)).toList();
    }

    public List<AddressDto> getAddressByEmpId(Long empId){
       List<Address> addresses=addressRepository.findByEmpId(empId);
       if (addresses.isEmpty()){
           throw new ResourceNotFoundException("No address found for employee id: "+empId);
       }
       return addresses.stream().map(address -> modelMapper.map(address,AddressDto.class)).toList();
    }

    private List<Address> saveOrUpdateAddressRequest(AddressRequest addressRequest){
        List<Address> listToSave=new ArrayList<>();
        for (AddressRequestDto addressRequestDto: addressRequest.getAddressRequestDtoList()){
            Address address=new Address();
            address.setId(addressRequestDto.getId() !=null ? addressRequestDto.getId() : null);
            address.setStreet(addressRequestDto.getStreet());
            address.setCity(addressRequestDto.getCity());
            address.setCountry(addressRequestDto.getCountry());
            address.setPinCode(addressRequestDto.getPinCode());
            address.setAddressType(addressRequestDto.getAddressType());
            address.setEmpId(addressRequest.getEmpId());
            listToSave.add(address);
        }
        return listToSave;
    }

}
