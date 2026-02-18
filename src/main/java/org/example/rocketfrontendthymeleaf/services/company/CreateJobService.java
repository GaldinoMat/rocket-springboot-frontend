package org.example.rocketfrontendthymeleaf.services.company;

import org.example.rocketfrontendthymeleaf.dto.CreateJob;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Service
public class CreateJobService {

    @Value("${host.api.jobs.api}")
    private String hostAPI;

    public String execute(CreateJob job, String token) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<CreateJob> request = new HttpEntity<>(job, headers);

        var url = hostAPI.concat("/company/job/");

        return restTemplate.postForObject(url, request, String.class);
    }
}
