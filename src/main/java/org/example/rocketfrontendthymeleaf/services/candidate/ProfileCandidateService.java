package org.example.rocketfrontendthymeleaf.services.candidate;

import org.example.rocketfrontendthymeleaf.dto.UserProfile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpClientErrorException.Unauthorized;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class ProfileCandidateService {

    @Value("${host.api.jobs.api}")
    private String hostAPI;

    public UserProfile execute(String token) throws Unauthorized {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(headers);

        var url = hostAPI.concat("/candidate/");

        try {
            ResponseEntity<UserProfile> result = restTemplate.exchange(url, HttpMethod.GET, request, UserProfile.class);

            return result.getBody();

        } catch (Unauthorized e) {
            throw new HttpClientErrorException(HttpStatus.UNAUTHORIZED);
        }
    }
}
