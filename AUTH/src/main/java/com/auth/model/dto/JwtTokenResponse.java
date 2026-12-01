package com.auth.model.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class JwtTokenResponse {
    private String token;
    private String type;
    private String validUntil;
}
