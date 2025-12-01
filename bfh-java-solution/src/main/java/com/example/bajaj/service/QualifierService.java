package com.example.bajaj.service;

import com.example.bajaj.dto.FinalQueryRequest;
import com.example.bajaj.dto.GenerateWebhookRequest;
import com.example.bajaj.dto.GenerateWebhookResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Service
public class QualifierService {

    private final WebClient webClient;

    @Value("${bfh.baseUrl:https://bfhldevapigw.healthrx.co.in}")
    private String baseUrl;

    @Value("${bfh.track:JAVA}")
    private String track;

    @Value("${bfh.name:Yamba Nanda Siva Sathvik}")
    private String name;

    @Value("${bfh.regNo:22bce2591}")
    private String regNo;

    @Value("${bfh.email:yamba.nanda2022@vitstudent.ac.in}")
    private String email;

    public QualifierService(WebClient webClient) {
        this.webClient = webClient;
    }

    public void execute() throws Exception {
        // Build a clean URL regardless of trailing/extra slashes in baseUrl
        String cleanBase = baseUrl.replaceAll("/+$", "");
        // If someone mistakenly put /hiring/generateWebhook in baseUrl, strip it:
        cleanBase = cleanBase.replaceAll("/hiring/generateWebhook$", "");
        String generateUrl = UriComponentsBuilder
                .fromHttpUrl(cleanBase)
                .pathSegment("hiring", "generateWebhook", track)
                .build()
                .toUriString();

        System.out.println("[BFH] baseUrl=" + baseUrl);
        System.out.println("[BFH] Calling generateWebhook: " + generateUrl);

        // 1) Generate webhook & token
        GenerateWebhookRequest req = new GenerateWebhookRequest(name, regNo, email);

        GenerateWebhookResponse gen = webClient.post()
                .uri(generateUrl)
                .bodyValue(req)
                .retrieve()
                .bodyToMono(GenerateWebhookResponse.class)
                .block();

        if (gen == null || gen.getWebhook() == null || gen.getAccessToken() == null) {
            throw new IllegalStateException("Failed to get webhook or accessToken from generateWebhook");
        }

        // 2) Choose question by last two digits of regNo
        String digitsOnly = regNo.replaceAll("\\D", "");
        String lastTwoDigits = digitsOnly.length() >= 2
                ? digitsOnly.substring(digitsOnly.length() - 2)
                : digitsOnly;

        boolean isOdd = true;
        try {
            isOdd = (Integer.parseInt(lastTwoDigits) % 2) == 1;
        } catch (NumberFormatException ignored) { }

        String sqlPath = isOdd ? "sql/q1.sql" : "sql/q2.sql";
        String finalQuery = loadSql(sqlPath);

        // 3) Submit final query to webhook using JWT in Authorization header
        FinalQueryRequest payload = new FinalQueryRequest(finalQuery);

        System.out.println("[BFH] Submitting final query to webhook: " + gen.getWebhook());

        webClient.post()
                .uri(gen.getWebhook())
                .headers(h -> h.set("Authorization", gen.getAccessToken()))
                .body(BodyInserters.fromValue(payload))
                .retrieve()
                .bodyToMono(String.class)
                .doOnError(err -> System.err.println("[BFH] Submission failed: " + err.getMessage()))
                .onErrorResume(err -> Mono.empty())
                .block();

        System.out.println("[BFH] Submission done.");
    }

    private String loadSql(String path) throws Exception {
        ClassPathResource res = new ClassPathResource(path);
        return StreamUtils.copyToString(res.getInputStream(), StandardCharsets.UTF_8).trim();
    }
}
