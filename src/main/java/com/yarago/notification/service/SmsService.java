package com.yarago.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * SMS Service for sending SMS notifications
 * Currently a mock implementation - replace with actual SMS gateway integration
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SmsService {

    @Value("${notification.sms.provider:MOCK}")
    private String provider;

    @Value("${notification.sms.sender-id:YARAGO}")
    private String senderId;

    @Value("${notification.sms.enabled:true}")
    private boolean enabled;

    public boolean sendSms(String phoneNumber, String message) {
        if (!enabled) {
            log.warn("SMS service is disabled");
            return false;
        }

        log.info("Sending SMS to {} via provider {}", phoneNumber, provider);
        log.debug("SMS Content: {}", message);

        try {
            // Mock implementation - simulates successful SMS sending
            if ("MOCK".equals(provider)) {
                log.info("MOCK SMS sent successfully to {}", phoneNumber);
                log.info("SMS Content: {}", message);
                return true;
            }

            // TODO: Integrate with actual SMS gateway (Twilio, MSG91, etc.)
            // Example:
            // HttpResponse response = sendToGateway(phoneNumber, message);
            // return response.getStatusCode() == 200;

            return true;

        } catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", phoneNumber, e.getMessage(), e);
            return false;
        }
    }

    public boolean sendBulkSms(String[] phoneNumbers, String message) {
        log.info("Sending bulk SMS to {} recipients", phoneNumbers.length);

        int successCount = 0;
        for (String phoneNumber : phoneNumbers) {
            if (sendSms(phoneNumber, message)) {
                successCount++;
            }
        }

        log.info("Bulk SMS sent: {}/{} successful", successCount, phoneNumbers.length);
        return successCount > 0;
    }
}
