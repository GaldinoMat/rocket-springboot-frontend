package org.example.rocketfrontendthymeleaf.services.candidate;

import org.example.rocketfrontendthymeleaf.dto.CreateCandidate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;


@Service
public class CreateCandidateService {

    @Value("${host.api.jobs.api}")
    private String hostAPI;

    public void execute(CreateCandidate candidate) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CreateCandidate> request = new HttpEntity<>(candidate, headers);

        var url = hostAPI.concat("/candidate/");

        restTemplate.postForObject(url, request, String.class);
    }
}
