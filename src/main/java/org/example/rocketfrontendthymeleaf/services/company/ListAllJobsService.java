package org.example.rocketfrontendthymeleaf.services.company;

import org.example.rocketfrontendthymeleaf.dto.Job;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class ListAllJobsService {

    @Value("${host.api.jobs.api}")
    private String hostAPI;

    public List<Job> execute(String token) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<Object> httpEntity = new HttpEntity<>(headers);

        ParameterizedTypeReference<List<Job>> responseType = new ParameterizedTypeReference<List<Job>>() {
        };

        var url = hostAPI.concat("/company/job/");

        return restTemplate.exchange(url, HttpMethod.GET, httpEntity, responseType).getBody();
    }
}
