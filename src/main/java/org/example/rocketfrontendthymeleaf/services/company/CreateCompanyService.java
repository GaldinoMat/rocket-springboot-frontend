package org.example.rocketfrontendthymeleaf.services.company;

import org.example.rocketfrontendthymeleaf.dto.CreateCompany;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class CreateCompanyService {

    @Value("${host.api.jobs.api}")
    private String hostAPI;

    public String execute(CreateCompany company) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CreateCompany> request = new HttpEntity<>(company, headers);

        var url = hostAPI.concat("/company/");

        return restTemplate.postForObject(url, request, String.class);
    }
}
