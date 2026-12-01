package com.apiGateway.filter;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import java.util.List;
import java.util.function.Predicate;

@Component
public class Vaildator {
    private final AntPathMatcher antPathMatcher=new AntPathMatcher();
    public static final List<String> endPoints=List.of(
            "/register-user",
            "/generate-token",
            "/validate-token/{token}"
    );

    public Predicate<ServerHttpRequest> predicate= serverHttpRequest -> {
        String requestPath=serverHttpRequest.getURI().getPath();
        return endPoints.stream()
                .noneMatch(uri->antPathMatcher.match(uri,requestPath));
    };
}
