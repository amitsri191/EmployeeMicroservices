package com.address.config;

import com.address.exception.CustomException;
import com.address.exception.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.module.paramnames.ParameterNamesModule;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

public class CustomErrorDecoder implements ErrorDecoder {
    @Override
    public Exception decode(String s, Response response) {
        ObjectMapper objectMapper=new ObjectMapper();
        objectMapper.findAndRegisterModules();
        try(InputStream is=response.body().asInputStream()){
            ErrorResponse errorResponse=objectMapper.readValue(is,ErrorResponse.class);
            return new CustomException(errorResponse.getMessage(),errorResponse.getStatus());
        } catch (IOException e) {
            return new CustomException("INTERNAL_SERVER_ERROR");
        }
    }
}
