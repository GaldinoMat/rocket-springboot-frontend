package org.example.rocketfrontendthymeleaf.dto;

import lombok.Data;

@Data
public class CreateCandidate {
    private String userName;
    private String password;
    private String name;
    private String email;
    private String description;

}
