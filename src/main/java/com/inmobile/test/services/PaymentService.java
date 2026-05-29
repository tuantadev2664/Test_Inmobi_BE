package com.inmobile.test.services;

import com.inmobile.test.configuration.PaymentConfiguration;
import com.inmobile.test.dtos.responses.PaymentResponse;
import com.inmobile.test.mapper.UserMapper;
import com.inmobile.test.models.User;
import com.inmobile.test.repositories.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final UserRepository userRepository;
    private final RedisTemplate<String, String> redisTemplate;
    @Autowired
    private ObjectMapper objectMapper;
    private final UserMapper userMapper;

    public PaymentResponse createPayment(String ipAddr, Long userId) throws Exception{

        long amount = 1000000;

        String vnp_TxnRef = PaymentConfiguration.getRandomNumber(8);
        String vnp_TmnCode = PaymentConfiguration.vnp_TmnCode;

        Map<String, String> vnp_Params = new HashMap<>();
            vnp_Params.put("vnp_Version", PaymentConfiguration.vnp_Version);
            vnp_Params.put("vnp_Command", PaymentConfiguration.vnp_Command);
            vnp_Params.put("vnp_TmnCode", vnp_TmnCode);
            vnp_Params.put("vnp_Amount", String.valueOf(amount));
            vnp_Params.put("vnp_CurrCode", "VND");
            vnp_Params.put("vnp_BankCode", "NCB");
            vnp_Params.put("vnp_TxnRef", vnp_TxnRef);
            vnp_Params.put("vnp_OrderInfo", "Thanh toan don hang:" + userId);
            vnp_Params.put("vnp_OrderType", PaymentConfiguration.orderType);
            vnp_Params.put("vnp_Locale", "vn");
            vnp_Params.put("vnp_ReturnUrl", PaymentConfiguration.vnp_ReturnUrl);
            vnp_Params.put("vnp_IpAddr", ipAddr);

        Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        String vnp_CreateDate = formatter.format(cld.getTime());
            vnp_Params.put("vnp_CreateDate", vnp_CreateDate);

            cld.add(Calendar.MINUTE, 15);
        String vnp_ExpireDate = formatter.format(cld.getTime());
            vnp_Params.put("vnp_ExpireDate", vnp_ExpireDate);

        List fieldNames = new ArrayList(vnp_Params.keySet());
            Collections.sort(fieldNames);
        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();
        Iterator itr = fieldNames.iterator();
            while (itr.hasNext()) {
            String fieldName = (String) itr.next();
            String fieldValue = (String) vnp_Params.get(fieldName);
            if ((fieldValue != null) && (fieldValue.length() > 0)) {
                //Build hash data
                hashData.append(fieldName);
                hashData.append('=');
                hashData.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString()));
                //Build query
                query.append(URLEncoder.encode(fieldName, StandardCharsets.US_ASCII.toString()));
                query.append('=');
                query.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString()));
                if (itr.hasNext()) {
                    query.append('&');
                    hashData.append('&');
                }
            }
        }
        String queryUrl = query.toString();
        String vnp_SecureHash = PaymentConfiguration.hmacSHA512(PaymentConfiguration.secretKey, hashData.toString());
        queryUrl += "&vnp_SecureHash=" + vnp_SecureHash;
        String paymentUrl = PaymentConfiguration.vnp_PayUrl + "?" + queryUrl;

        PaymentResponse paymentResponse = new PaymentResponse();
            paymentResponse.setStatus("OK");
            paymentResponse.setMessage("Successfully");
            paymentResponse.setURL(paymentUrl);

            return paymentResponse;
    }

    @Transactional
    public String handleCallback(String responseCode, Long userId) throws Exception {

        if (!"00".equals(responseCode)) {
            throw new Exception("Payment failed with code: " + responseCode);
        }

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new Exception("User not found"));
        user.setTurns(user.getTurns() + 5);
        userRepository.save(user);

        String cacheKey = "user:profile:" + userId;

        try {
            log.info("cache update for: " + user.getEmail());
            String jsonToCache = objectMapper.writeValueAsString(userMapper.toUserDTO(user));

            // Save to Redis with an expiration time of 10 minutes
            redisTemplate.opsForValue().set(cacheKey, jsonToCache, Duration.ofMinutes(10));
        } catch (JacksonException e) {
            log.error("Error writing cache for user " + userId, e);
        }

        return "Payment success, added 5 turns";
    }
}
