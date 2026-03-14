package com.example.demo.controller;

import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.Payment;
import com.example.demo.model.PaymentStatus;
import com.example.demo.repository.OrderRepository;
import com.example.demo.service.PaymentService;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;

import jakarta.transaction.Transactional;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService paymentService;
    private final OrderRepository orderRepository;

    @Value("${razorpay.key_id}") 
    private String keyId; 
    
   @Value("${razorpay.key_secret}") 
   private String keySecret;

    public PaymentController(PaymentService paymentService,
                             OrderRepository orderRepository
                           ) {
        this.paymentService = paymentService;
        this.orderRepository = orderRepository;
        
    }

    // ✅ Verify Razorpay payment signature
    @Transactional
    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(@RequestBody Map<String, String> payload) {
        String razorpayOrderId = payload.get("razorpay_order_id");
        String paymentId = payload.get("razorpay_payment_id");
        String signature = payload.get("razorpay_signature");

        try {
            // Build JSON for signature verification
            JSONObject json = new JSONObject();
            json.put("razorpay_order_id", razorpayOrderId);
            json.put("razorpay_payment_id", paymentId);
            json.put("razorpay_signature", signature);

            // Verify signature using Razorpay utility
            boolean isValid = Utils.verifyPaymentSignature(json, keySecret);

            // ✅ Fetch order by Razorpay order ID
            Order order = orderRepository.findByRazorpayOrderId(razorpayOrderId)
                    .orElseThrow(() -> new RuntimeException("Order not found for Razorpay ID: " + razorpayOrderId));

         // ✅ Step 3: Fetch payment details from Razorpay API 
            RazorpayClient razorpay = new RazorpayClient(keyId, keySecret); 
            com.razorpay.Payment paymentDetails = razorpay.payments.fetch(paymentId); 
            JSONObject paymentJson = paymentDetails.toJson(); 
            String method = paymentJson.getString("method"); // card / upi / wallet 
            String bank = paymentJson.optString("bank"); 
            String wallet = paymentJson.optString("wallet");
            // Build Payment entity
            Payment payment = new Payment();
            payment.setPaymentId(paymentId);
            payment.setRazorpayOrderId(razorpayOrderId);
            payment.setSignature(signature);
            payment.setAmount(order.getTotalAmount());
            payment.setStatus(isValid ? PaymentStatus.SUCCESS : PaymentStatus.FAILED);
            payment.setMethod(method); // actual method from Razorpay 
            payment.setBank(bank); 
            payment.setWallet(wallet);
            payment.setOrder(order);
            order.setPayment(payment); 
           

            // Save payment
            paymentService.savePayment(payment);
//            orderRepository.save(order);

            // ✅ Update order status based on payment verification
            if (isValid) {
                order.setStatus(OrderStatus.CONFIRMED); // or use enum directly
            } else {
                order.setStatus(OrderStatus.FAILED);
            }
            orderRepository.save(order);

            return ResponseEntity.ok(isValid ? "Payment verified successfully"
                                             : "Payment verification failed");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Verification error: " + e.getMessage());
        }
    }

}
