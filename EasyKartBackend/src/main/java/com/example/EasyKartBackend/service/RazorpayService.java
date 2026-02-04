package com.example.EasyKartBackend.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import jakarta.annotation.PostConstruct;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RazorpayService {

    private static final Logger log = LoggerFactory.getLogger(RazorpayService.class);

    private RazorpayClient razorpayClient;

    @Value("${razorpay.key_id:}")
    private String keyId;

    @Value("${razorpay.key_secret:}")
    private String keySecret;

    public String getKeySecret() {
        return keySecret;
    }

    @PostConstruct
    public void init() throws Exception {
        if (keyId == null || keyId.isBlank() ||
            keySecret == null || keySecret.isBlank()) {

            log.warn("⚠️ Razorpay keys not configured. Payment features are DISABLED.");
            return; // App will still start
        }

        log.info("Initializing Razorpay client...");
        this.razorpayClient = new RazorpayClient(keyId, keySecret);
        log.info("Razorpay client initialized successfully.");
    }

    public String createOrder(int amountInRupees) throws Exception {
        if (razorpayClient == null) {
            throw new IllegalStateException("Razorpay is not configured");
        }

        log.info("Creating Razorpay order of amount: ₹{}", amountInRupees);

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountInRupees * 100);
        orderRequest.put("currency", "INR");
        orderRequest.put("payment_capture", 1);

        Order order = razorpayClient.orders.create(orderRequest);

//        log.info("Razorpay order created successfully. OrderId: {}", order.get("id"));
        return order.toString();
    }
}
