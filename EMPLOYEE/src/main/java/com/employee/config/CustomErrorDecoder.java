package com.employee.config;

import com.employee.exception.CustomException;

import com.employee.exception.ErrorReponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;


import java.io.IOException;
import java.io.InputStream;

public class CustomErrorDecoder implements ErrorDecoder {
    @Override
    public Exception decode(String s, Response response) {
        ObjectMapper objectMapper=new ObjectMapper();
        objectMapper.findAndRegisterModules();
        try(InputStream is=response.body().asInputStream()){
            ErrorReponse errorReponse=objectMapper.readValue(is,ErrorReponse.class);
            return new CustomException(errorReponse.getMessage(),errorReponse.getStatus());
        } catch (IOException e) {
            return new CustomException("INTERNAL_SERVER_ERROR");
        }
    }
}
