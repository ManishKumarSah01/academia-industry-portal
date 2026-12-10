package com.industryx.portal.dto.response;

import lombok.Data;
import java.time.LocalDate;

@Data
public class CertificateResponse {
    private Long id;
    private String name;
    private String issuingOrganization;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private String credentialUrl;
    private String domain;
}
