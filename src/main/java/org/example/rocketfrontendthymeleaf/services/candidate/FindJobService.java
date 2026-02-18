package org.example.rocketfrontendthymeleaf.services.candidate;

import org.example.rocketfrontendthymeleaf.dto.Job;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Service
public class FindJobService {

    @Value("${host.api.jobs.api}")
    private String hostAPI;

    public List<Job> execute(String token, String filter) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(headers);

        var url = hostAPI.concat("/candidate/job");

        UriComponentsBuilder builder = UriComponentsBuilder.fromUri(URI.create(url)).queryParam("filter", filter);

        ParameterizedTypeReference<List<Job>> responseType = new ParameterizedTypeReference<List<Job>>() {
        };

        try {
            ResponseEntity<List<Job>> result = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, request, responseType);

            return result.getBody();

        } catch (HttpClientErrorException.Unauthorized e) {
            throw new HttpClientErrorException(HttpStatus.UNAUTHORIZED);
        }
    }
}
