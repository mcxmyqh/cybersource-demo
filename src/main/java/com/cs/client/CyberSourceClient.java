package com.cs.client;

import com.cs.BinarySecurityTokenHandler;
import com.cs.util.PropertiesUtil;
import com.cybersource.stub.BillTo;
import com.cybersource.stub.CCAuthService;
import com.cybersource.stub.CCCaptureService;
import com.cybersource.stub.CCCreditService;
import com.cybersource.stub.Card;
import com.cybersource.stub.ITransactionProcessor;
import com.cybersource.stub.Item;
import com.cybersource.stub.PurchaseTotals;
import com.cybersource.stub.ReplyMessage;
import com.cybersource.stub.RequestMessage;
import com.cybersource.stub.TransactionProcessor;
import com.cybersource.stub.VoidService;
import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.handler.Handler;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

@Component
public class CyberSourceClient {

    public ReplyMessage createPayTransaction() throws IOException {

        List<Item> items = new ArrayList<>();

        Item item1 = new Item();
        item1.setId(new BigInteger("0"));
        item1.setUnitPrice("12.00");
        item1.setQuantity(String.valueOf(new BigInteger("2")));
        items.add(item1);

        AuthResult authResult = processPaymentAuth(items);

        if (authResult != null) {

            RequestMessage request = new RequestMessage();
            Properties userDefinedProperties = PropertiesUtil.loadProperties();

            request.setMerchantID(userDefinedProperties.getProperty("MERCHANT_ID"));

            request.setMerchantReferenceCode(java.util.UUID.randomUUID().toString());

            CCCaptureService captureService = new CCCaptureService();
            captureService.setRun("true");
            captureService.setAuthRequestID(authResult.getRequestId());
            request.setCcCaptureService(captureService);

            PurchaseTotals purchaseTotals = new PurchaseTotals();
            purchaseTotals.setCurrency("HKD");
            purchaseTotals.setGrandTotalAmount("24.00");
            request.setPurchaseTotals(purchaseTotals);

            ITransactionProcessor stub = getITransactionProcessor();

            ReplyMessage reply = stub.runTransaction(request);

            System.out.println("=== 扣款结果 ===");
            System.out.println("decision = " + reply.getDecision());
            System.out.println("reasonCode = " + reply.getReasonCode());
            System.out.println("requestID = " + reply.getRequestID());

            return reply;
        }
        return null;
    }


    public ReplyMessage doRefund(String refNo, String requestId) throws IOException {
        Properties userDefinedProperties = PropertiesUtil.loadProperties();

        RequestMessage request = new RequestMessage();

        request.setClientLibrary("JAXWS");
        request.setClientLibraryVersion(userDefinedProperties.getProperty("LIB_VERSION"));
        request.setClientEnvironment(
                System.getProperty("os.name") + "/" + System.getProperty("os.version") + "/" + System.getProperty("java.vendor") + "/" +
                        System.getProperty("java.version"));
        System.setProperty("com.sun.xml.ws.transport.http.client.HttpTransportPipe.dump", "true");
        System.setProperty("com.sun.xml.internal.ws.transport.http.client.HttpTransportPipe.dump", "true");
        System.setProperty("com.sun.xml.ws.transport.http.HttpAdapter.dump", "true");
        System.setProperty("com.sun.xml.internal.ws.transport.http.HttpAdapter.dump", "true");

        String merchantId = userDefinedProperties.getProperty("MERCHANT_ID");
        request.setMerchantID(merchantId);
        request.setMerchantReferenceCode(refNo);

        CCCreditService ccCreditService = new CCCreditService();
        ccCreditService.setRun("true");
        ccCreditService.setCaptureRequestID(requestId);
        request.setCcCreditService(ccCreditService);

        PurchaseTotals purchaseTotals = new PurchaseTotals();
        purchaseTotals.setCurrency("HKD");
        purchaseTotals.setGrandTotalAmount("24.00");
        request.setPurchaseTotals(purchaseTotals);

        try {

            ITransactionProcessor stub = getITransactionProcessor();

            ReplyMessage reply = stub.runTransaction(request);

            // To retrieve individual reply fields, follow these examples.
            System.out.println("decision = " + reply.getDecision());
            System.out.println("reasonCode = " + reply.getReasonCode());
            System.out.println("requestID = " + reply.getRequestID());
            System.out.println("requestToken = " + reply.getRequestToken());
//            System.out.println("ccAuthReply.reasonCode = " + reply.getCcAuthReply().getReasonCode());

            return reply;
        } catch (Exception e) {
            System.out.println("RemoteException: " + e);
        }

        return null;
    }

    public ReplyMessage doVoid(String refNo, String requestId) throws IOException {
        Properties userDefinedProperties = PropertiesUtil.loadProperties();

        RequestMessage request = new RequestMessage();

        request.setClientLibrary("JAXWS");
        request.setClientLibraryVersion(userDefinedProperties.getProperty("LIB_VERSION"));
        request.setClientEnvironment(
                System.getProperty("os.name") + "/" + System.getProperty("os.version") + "/" + System.getProperty("java.vendor") + "/" +
                        System.getProperty("java.version"));
        System.setProperty("com.sun.xml.ws.transport.http.client.HttpTransportPipe.dump", "true");
        System.setProperty("com.sun.xml.internal.ws.transport.http.client.HttpTransportPipe.dump", "true");
        System.setProperty("com.sun.xml.ws.transport.http.HttpAdapter.dump", "true");
        System.setProperty("com.sun.xml.internal.ws.transport.http.HttpAdapter.dump", "true");

        String merchantId = userDefinedProperties.getProperty("MERCHANT_ID");
        request.setMerchantID(merchantId);
        request.setMerchantReferenceCode(refNo);

        VoidService voidService = new VoidService();
        voidService.setRun("true");
        voidService.setVoidRequestID(requestId);
        request.setVoidService(voidService);

        try {

            ITransactionProcessor stub = getITransactionProcessor();

            ReplyMessage reply = stub.runTransaction(request);

            // To retrieve individual reply fields, follow these examples.
            System.out.println("decision = " + reply.getDecision());
            System.out.println("reasonCode = " + reply.getReasonCode());
            System.out.println("requestID = " + reply.getRequestID());
            System.out.println("requestToken = " + reply.getRequestToken());
//            System.out.println("ccAuthReply.reasonCode = " + reply.getCcAuthReply().getReasonCode());

            return reply;

        } catch (Exception e) {
            System.out.println("RemoteException: " + e);
        }

        return null;
    }

    private AuthResult processPaymentAuth(List<Item> items) throws IOException {
        Properties userDefinedProperties = PropertiesUtil.loadProperties();

        RequestMessage requestObj = new RequestMessage();

        requestObj.setMerchantID(userDefinedProperties.getProperty("MERCHANT_ID"));

        // Before using this example, replace the generic value with
        // your reference number for the current transaction.
        String uuid = UUID.randomUUID().toString();
        System.out.println("reference code: " + uuid);
        requestObj.setMerchantReferenceCode(uuid);

        // To help us troubleshoot any problems that you may encounter,
        // please include the following information about your application.
        requestObj.setClientLibrary("JAXWS");
        requestObj.setClientLibraryVersion(userDefinedProperties.getProperty("LIB_VERSION"));
        requestObj.setClientEnvironment(
                System.getProperty("os.name") + "/" + System.getProperty("os.version") + "/" + System.getProperty("java.vendor") + "/" +
                        System.getProperty("java.version"));
        System.setProperty("com.sun.xml.ws.transport.http.client.HttpTransportPipe.dump", "true");
        System.setProperty("com.sun.xml.internal.ws.transport.http.client.HttpTransportPipe.dump", "true");
        System.setProperty("com.sun.xml.ws.transport.http.HttpAdapter.dump", "true");
        System.setProperty("com.sun.xml.internal.ws.transport.http.HttpAdapter.dump", "true");


        requestObj.getItem().addAll(items);

        CCAuthService auth = new CCAuthService();
        auth.setRun("true");
        requestObj.setCcAuthService(auth);

        Card card = new Card();
        card.setAccountNumber("4000162118338078");
        card.setExpirationMonth(new BigInteger("09"));
        card.setExpirationYear(new BigInteger("2026"));
        requestObj.setCard(card);

        PurchaseTotals totals = new PurchaseTotals();
        totals.setCurrency("HKD");
        requestObj.setPurchaseTotals(totals);

        BillTo billTo = new BillTo();
        billTo.setFirstName("John");
        billTo.setLastName("Doe");
        billTo.setStreet1("1 Market St");
        billTo.setCity("San Francisco");
        billTo.setState("CA");
        billTo.setPostalCode("94105");
        billTo.setCountry("US");
        billTo.setEmail("test@example.com");
        requestObj.setBillTo(billTo);

        try {

            ITransactionProcessor stub = getITransactionProcessor();

            ReplyMessage reply = stub.runTransaction(requestObj);

            // To retrieve individual reply fields, follow these examples.
            System.out.println("decision = " + reply.getDecision());
            System.out.println("reasonCode = " + reply.getReasonCode());
            System.out.println("requestID = " + reply.getRequestID());
            System.out.println("requestToken = " + reply.getRequestToken());

            AuthResult authResult = new AuthResult();
            authResult.setRefNo(reply.getMerchantReferenceCode());
            authResult.setRequestId(reply.getRequestID());
            return authResult;

        } catch (Exception e) {
            System.out.println("RemoteException: " + e);
        }
        return null;
    }

    private static @NonNull ITransactionProcessor getITransactionProcessor() {

        TransactionProcessor service = new TransactionProcessor();
        service.setHandlerResolver(portInfo -> {
            List<Handler> handlerList = new ArrayList<>();
            handlerList.add(new BinarySecurityTokenHandler());
            return handlerList;
        });

        ITransactionProcessor stub = service.getPortXML();

        ((BindingProvider) stub).getRequestContext()
                                .put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, "https://ics2wstest.ic3.com/commerce/1.x/transactionProcessor");
        return stub;
    }

    @Setter
    @Getter
    private static class AuthResult {
        private String refNo;
        private String requestId;
    }

}
