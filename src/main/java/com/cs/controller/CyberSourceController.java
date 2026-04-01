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

@RestController
@RequestMapping("/cybersource")
public class CyberSourceController {
    @Autowired
    private CyberSourceClient cyberSourceClient;

    @PostMapping("/create")
    public ResponseEntity<?> authorizePayment() {
        try {
            ReplyMessage reply = cyberSourceClient.createPayTransaction();
            return ResponseEntity.ok(reply.getDecision());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @PostMapping("refund")
    public String doRefund(@RequestParam String refNo, @RequestParam String requestId) throws IOException {
        cyberSourceClient.doRefund(refNo, requestId);
        return "ok";
    }

    @PostMapping("void")
    public String doVoid(@RequestParam String refNo, @RequestParam String requestId) throws IOException {
        cyberSourceClient.doVoid(refNo, requestId);
        return "ok";
    }

    @PostMapping("pay/notify")
    public String notify(@RequestParam("decision") String decision) {
        System.out.println("------decision: " + decision);
        return "redirect:/page/sop";
    }
}
