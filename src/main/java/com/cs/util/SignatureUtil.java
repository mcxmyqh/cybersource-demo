package com.cs.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

public class SignatureUtil {

    public static String sign(Map<String, String> params, String secretKey) {
        StringBuilder sb = new StringBuilder();
        String[] fields = params.get("signed_field_names").split(",");
        for (String field : fields) {
            sb.append(field).append("=").append(params.get(field)).append(",");
        }
        sb.setLength(sb.length() - 1);
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getEncoder().encodeToString(mac.doFinal(sb.toString().getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new RuntimeException("Signature generation failed", ex);
        }
    }

    public static boolean isSignatureValid(Map<String, String> params, String secretKey, String givenSignature) {
        String expectedSignature = sign(params, secretKey);
        return expectedSignature.equals(givenSignature);
    }
}
