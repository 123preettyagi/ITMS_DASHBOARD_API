package com.example.auth.service;

import java.util.Base64;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.example.auth.config.ParivahanProperties;
import com.example.auth.dto.ChallanDocs;
import com.example.auth.dto.ViewDocumentApiRequest;
import com.example.auth.dto.ViewDocumentRequest;
import com.example.auth.dto.ViewDocumentResponse;
import com.example.auth.exception.ParivahanApiException;

@Service
public class ParivahanDocumentService {

    private static final Logger log = LoggerFactory.getLogger(ParivahanDocumentService.class);
    private static final String SUCCESS_CODE = "ECN001";
    private static final String NOT_FOUND_CODE = "ECN996";

    private final RestTemplate restTemplate;
    private final ParivahanProperties properties;
    private final ParivahanTokenService tokenService;

    public ParivahanDocumentService(@Qualifier("parivahanRestTemplate") RestTemplate restTemplate,
                                    ParivahanProperties properties,
                                    ParivahanTokenService tokenService) {
        this.restTemplate = restTemplate;
        this.properties = properties;
        this.tokenService = tokenService;
    }

    public ViewDocumentResponse viewDocument(ViewDocumentApiRequest request) {
        String token = tokenService.getToken();

        ViewDocumentRequest body = new ViewDocumentRequest(new ChallanDocs(
                request.challanNo(),
                request.stateCode(),
                request.docPurpose(),
                request.docCode()));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setBearerAuth(token);

        HttpEntity<ViewDocumentRequest> entity = new HttpEntity<>(body, headers);
        String url = properties.getView().getUrl();

        log.info("Calling Parivahan view-document API. challanNo={}, stateCode={}, docPurpose={}, docCode={}",
                request.challanNo(), request.stateCode(), request.docPurpose(), request.docCode());

        try {
            ResponseEntity<ViewDocumentResponse> response =
                    restTemplate.exchange(url, HttpMethod.POST, entity, ViewDocumentResponse.class);

            ViewDocumentResponse resp = response.getBody();
            if (resp == null) {
                throw new ParivahanApiException("Empty response body from view-document API");
            }
            log.info("Parivahan responded. statusCode={}, statusDesc={}", resp.statusCode(), resp.statusDesc());

            if (!SUCCESS_CODE.equalsIgnoreCase(resp.statusCode())) {
                if (NOT_FOUND_CODE.equalsIgnoreCase(resp.statusCode())) {
                    throw new ParivahanApiException("Document not found (ECN996): " + resp.statusDesc());
                }
                throw new ParivahanApiException(
                        "View-document API failed. statusCode=" + resp.statusCode() + ", statusDesc=" + resp.statusDesc());
            }
            return resp;
        } catch (HttpStatusCodeException e) {
            // If the upstream returns 401/403, drop the cached token so the next call refreshes it.
            if (e.getStatusCode().value() == 401 || e.getStatusCode().value() == 403) {
                tokenService.invalidate();
            }
            throw new ParivahanApiException(
                    "View-document API returned HTTP " + e.getStatusCode() + ": " + e.getResponseBodyAsString(), e);
        } catch (RestClientException e) {
            throw new ParivahanApiException("Error calling view-document API at " + url, e);
        }
    }

    public byte[] decodeFileContent(String fileContent) {
        if (fileContent == null || fileContent.isBlank()) {
            throw new ParivahanApiException("fileContent is empty in the Parivahan response");
        }
        String cleaned = fileContent.replaceAll("\\s", "");
        try {
            return Base64.getDecoder().decode(cleaned);
        } catch (IllegalArgumentException e) {
            try {
                return Base64.getMimeDecoder().decode(cleaned);
            } catch (IllegalArgumentException ex) {
                throw new ParivahanApiException("fileContent is not valid Base64", ex);
            }
        }
    }
    
}