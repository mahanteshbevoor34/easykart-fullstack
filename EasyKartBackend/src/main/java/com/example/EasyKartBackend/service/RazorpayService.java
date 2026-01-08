package com.example.EasyKartBackend.service;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
/**
 * Service responsible for integration with Razorpay API.
 * Handles creation of payment orders and provides key secret for verification.
 */
@Service
public class RazorpayService {
    private static final Logger log = LoggerFactory.getLogger(RazorpayService.class);
    private RazorpayClient razorpayClient;
    @Value("${razorpay.key_secret}")
    private String keySecret;
    public String getKeySecret() {
        return keySecret;
    }
    /**
     * Initializes Razorpay client using API keys.
     *
     * @param keyId Razorpay key ID
     * @param keySecret Razorpay secret key
     * @throws Exception if Razorpay client fails to initialize
     */
    public RazorpayService(
            @Value("${razorpay.key_id}") String keyId,
            @Value("${razorpay.key_secret}") String keySecret) throws Exception {
        log.info("Initializing Razorpay client...");
        this.razorpayClient = new RazorpayClient(keyId, keySecret);
        log.info("Razorpay client initialized successfully.");
    }
    /**
     * Creates a payment order in Razorpay.
     *
     * @param amountInRupees order amount in rupees (not paise)
     * @return JSON string of created Razorpay order
     * @throws Exception if API call fails
     */
    public String createOrder(int amountInRupees) throws Exception {
        log.info("Creating Razorpay order of amount: ₹{}", amountInRupees);
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountInRupees * 100); // convert to paise
        orderRequest.put("currency", "INR");
        orderRequest.put("payment_capture", 1);
        Order order = razorpayClient.orders.create(orderRequest);
        log.info("Razorpay order created successfully. OrderId: {}", order);
        return order.toString();
    }
}