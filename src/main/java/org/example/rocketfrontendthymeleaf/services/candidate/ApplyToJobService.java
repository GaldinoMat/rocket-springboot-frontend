package org.example.rocketfrontendthymeleaf.services.candidate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Service
public class ApplyToJobService {

    @Value("${host.api.jobs.api}")
    private String hostAPI;

    public void execute(String token, UUID jobId) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<UUID> request = new HttpEntity<>(jobId, headers);

        String url = hostAPI.concat("/candidate/job/apply");

        restTemplate.postForObject(url, request, String.class);
    }
}
