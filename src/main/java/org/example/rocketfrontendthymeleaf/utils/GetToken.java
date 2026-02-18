package org.example.rocketfrontendthymeleaf.utils;

import org.springframework.security.core.context.SecurityContextHolder;

public class GetToken {
    public static String getToken() {
        return SecurityContextHolder.getContext().getAuthentication().getDetails().toString();
    }
}
