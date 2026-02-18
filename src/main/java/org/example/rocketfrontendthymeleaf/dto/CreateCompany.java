package org.example.rocketfrontendthymeleaf.dto;

import lombok.Data;

@Data
public class CreateCompany {
    private String userName;
    private String website;
    private String password;
    private String name;
    private String email;
    private String description;
}
