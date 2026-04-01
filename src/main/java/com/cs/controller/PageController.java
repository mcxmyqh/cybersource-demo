package com.cs.controller;

import com.cs.property.ProfileProperty;
import com.cs.util.SignatureUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

@Controller
@RequestMapping("/page")
public class PageController {
    @Autowired
    private ProfileProperty profileProperty;

    @GetMapping("/test")
    public String test(Model model) {
        model.addAttribute("name", "Spring Boot + Thymeleaf");
        return "test";
    }

    @GetMapping("/soap")
    public String sopPay(Model model) {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("access_key", profileProperty.getAccessKey());
        params.put("profile_id", profileProperty.getProfileId());
        params.put("transaction_uuid", Instant.now().toString());
        params.put("signed_date_time", getUTCDateTime());
        params.put("transaction_type", "sale");
        params.put("reference_number", "ORDER-" + System.currentTimeMillis());
        params.put("amount", "10.00");
        params.put("currency", "HKD");
        params.put("locale", "en-us");
        params.put("unsigned_field_names", "");
        params.put("bill_to_email", "11@11.com");
        params.put("bill_to_address_line1", "ZH line 1");
        params.put("bill_to_address_city", "Mountain View");
        params.put("bill_to_address_postal_code", "94043");
        params.put("bill_to_address_state", "CA");
        params.put("bill_to_address_country", "US");
        params.put("bill_to_forename", "test");
        params.put("bill_to_surname", "test");

        List<String> keys = new LinkedList<>(params.keySet());
        keys.add("signed_field_names");
        String signedFields = String.join(",", keys);
        params.put("signed_field_names", signedFields);

        String signature = SignatureUtil.sign(params, profileProperty.getSecretKey());
        params.put("signature", signature);

        model.addAttribute("endpoint", profileProperty.getEndpoint());
        model.addAttribute("params", params);
        return "sop_pay";
    }

    private String getUTCDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));

        return sdf.format(new Date());
    }
}
