package org.example.rocketfrontendthymeleaf.services.candidate;

import org.example.rocketfrontendthymeleaf.dto.Token;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class CandidateService {

    @Value("${host.api.jobs.api}")
    private String hostAPI;

    public Token execute(String userName, String password) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> mapData = new HashMap<>();
        mapData.put("userName", userName);
        mapData.put("password", password);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(mapData, headers);

        var url = hostAPI.concat("/candidate/auth");

        return restTemplate.postForObject(url, request, Token.class);
    }
}
