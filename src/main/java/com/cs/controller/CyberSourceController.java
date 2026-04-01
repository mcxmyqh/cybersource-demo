package com.cs.controller;

import com.cs.client.CyberSourceClient;
import com.cybersource.stub.ReplyMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/cybersource")
public class CyberSourceController {
    @Autowired
    private CyberSourceClient cyberSourceClient;

    @PostMapping("/create")
    public ResponseEntity<?> authorizePayment() {
        try {
            ReplyMessage reply = cyberSourceClient.createPayTransaction();
            Map<String, String> response = new HashMap<>();
            response.put("decision", reply.getDecision());
            response.put("requestId", reply.getRequestID());
            response.put("refNo", reply.getMerchantReferenceCode());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @PostMapping("refund")
    public ResponseEntity<?> doRefund(@RequestParam String refNo, @RequestParam String requestId) throws IOException {
        ReplyMessage reply = cyberSourceClient.doRefund(refNo, requestId);
        Map<String, String> response = new HashMap<>();
        response.put("decision", reply.getDecision());
        response.put("requestId", reply.getRequestID());
        response.put("refNo", reply.getMerchantReferenceCode());
        return ResponseEntity.ok(response);
    }

    @PostMapping("void")
    public ResponseEntity<?> doVoid(@RequestParam String refNo, @RequestParam String requestId) throws IOException {
        ReplyMessage reply = cyberSourceClient.doVoid(refNo, requestId);
        Map<String, String> response = new HashMap<>();
        response.put("decision", reply.getDecision());
        response.put("requestId", reply.getRequestID());
        response.put("refNo", reply.getMerchantReferenceCode());
        return ResponseEntity.ok(response);
    }

    @PostMapping("pay/notify")
    public String notify(@RequestParam("decision") String decision) {
        System.out.println("------decision: " + decision);
        return "redirect:/page/sop";
    }
}
