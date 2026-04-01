package com.cs.property;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "cybersource")
public class ProfileProperty {
    private String accessKey;
    private String profileId;
    private String secretKey;
    private String endpoint;
    private String responseUrl;
}
