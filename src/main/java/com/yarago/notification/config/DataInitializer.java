package com.yarago.notification.config;

import com.yarago.notification.dto.TemplateRequest;
import com.yarago.notification.enums.NotificationType;
import com.yarago.notification.repository.NotificationTemplateRepository;
import com.yarago.notification.service.TemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Initialize notification templates on application startup
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final TemplateService templateService;
    private final NotificationTemplateRepository templateRepository;

    @Override
    public void run(String... args) {
        log.info("Initializing notification templates...");

        // Only initialize if templates don't exist
        if (!templateRepository.existsByTemplateCode("APPOINTMENT_CONFIRMATION")) {
            initializeTemplates();
        } else {
            log.info("Templates already exist, skipping initialization");
        }
    }

    private void initializeTemplates() {
        // 1. APPOINTMENT_CONFIRMATION
        createTemplate(TemplateRequest.builder()
                .templateCode("APPOINTMENT_CONFIRMATION")
                .templateName("Appointment Confirmation")
                .templateType(NotificationType.SMS)
                .category("APPOINTMENT")
                .body("Dear {patientName}, your appointment is confirmed for {date} at {time} with {doctorName}. Token: {tokenNumber}. - Yarago Eye Hospital")
                .isActive(true)
                .build());

        // 2. APPOINTMENT_REMINDER
        createTemplate(TemplateRequest.builder()
                .templateCode("APPOINTMENT_REMINDER")
                .templateName("Appointment Reminder")
                .templateType(NotificationType.SMS)
                .category("APPOINTMENT")
                .body("Reminder: Your appointment at Yarago Eye Hospital is tomorrow at {time}. Token: {tokenNumber}. Please arrive 15 minutes early.")
                .isActive(true)
                .build());

        // 3. APPOINTMENT_CANCELLED
        createTemplate(TemplateRequest.builder()
                .templateCode("APPOINTMENT_CANCELLED")
                .templateName("Appointment Cancelled")
                .templateType(NotificationType.SMS)
                .category("APPOINTMENT")
                .body("Dear {patientName}, your appointment scheduled for {date} at {time} has been cancelled. Please contact us to reschedule. - Yarago Eye Hospital")
                .isActive(true)
                .build());

        // 4. BILL_GENERATED
        createTemplate(TemplateRequest.builder()
                .templateCode("BILL_GENERATED")
                .templateName("Bill Generated")
                .templateType(NotificationType.SMS)
                .category("BILLING")
                .body("Bill #{billNumber} of Rs.{amount} has been generated. Please visit the billing counter for payment. - Yarago Eye Hospital")
                .isActive(true)
                .build());

        // 5. PAYMENT_RECEIVED
        createTemplate(TemplateRequest.builder()
                .templateCode("PAYMENT_RECEIVED")
                .templateName("Payment Received")
                .templateType(NotificationType.SMS)
                .category("BILLING")
                .body("Payment of Rs.{amount} received successfully. Receipt No: {receiptNumber}. Thank you for choosing Yarago Eye Hospital!")
                .isActive(true)
                .build());

        // 6. PRESCRIPTION_READY
        createTemplate(TemplateRequest.builder()
                .templateCode("PRESCRIPTION_READY")
                .templateName("Prescription Ready")
                .templateType(NotificationType.SMS)
                .category("PRESCRIPTION")
                .body("Dear {patientName}, your prescription is ready. Please collect it from the pharmacy counter. - Yarago Eye Hospital")
                .isActive(true)
                .build());

        // 7. FOLLOW_UP_REMINDER
        createTemplate(TemplateRequest.builder()
                .templateCode("FOLLOW_UP_REMINDER")
                .templateName("Follow-up Reminder")
                .templateType(NotificationType.SMS)
                .category("APPOINTMENT")
                .body("Dear {patientName}, your follow-up consultation is due on {date}. Please book an appointment. - Yarago Eye Hospital")
                .isActive(true)
                .build());

        // 8. OTP_VERIFICATION
        createTemplate(TemplateRequest.builder()
                .templateCode("OTP_VERIFICATION")
                .templateName("OTP Verification")
                .templateType(NotificationType.SMS)
                .category("SECURITY")
                .body("Your OTP for verification is {otp}. Valid for 10 minutes. Do not share with anyone. - Yarago Eye Hospital")
                .isActive(true)
                .build());

        // 9. WELCOME_PATIENT
        createTemplate(TemplateRequest.builder()
                .templateCode("WELCOME_PATIENT")
                .templateName("Welcome Patient")
                .templateType(NotificationType.SMS)
                .category("REGISTRATION")
                .body("Welcome to Yarago Eye Hospital! Your UHID is {uhid}. We look forward to serving you.")
                .isActive(true)
                .build());

        // 10. REPORT_READY
        createTemplate(TemplateRequest.builder()
                .templateCode("REPORT_READY")
                .templateName("Report Ready")
                .templateType(NotificationType.SMS)
                .category("INVESTIGATION")
                .body("Dear {patientName}, your test report is ready for collection. Please visit the reception. - Yarago Eye Hospital")
                .isActive(true)
                .build());

        // Email Templates

        // 11. APPOINTMENT_CONFIRMATION_EMAIL
        createTemplate(TemplateRequest.builder()
                .templateCode("APPOINTMENT_CONFIRMATION_EMAIL")
                .templateName("Appointment Confirmation Email")
                .templateType(NotificationType.EMAIL)
                .category("APPOINTMENT")
                .subject("Appointment Confirmation - Yarago Eye Hospital")
                .body("Dear {patientName},\n\nYour appointment has been confirmed:\n\nDate: {date}\nTime: {time}\nDoctor: {doctorName}\nToken Number: {tokenNumber}\n\nPlease arrive 15 minutes early with any previous medical records.\n\nBest regards,\nYarago Eye Hospital")
                .isActive(true)
                .build());

        // 12. BILL_GENERATED_EMAIL
        createTemplate(TemplateRequest.builder()
                .templateCode("BILL_GENERATED_EMAIL")
                .templateName("Bill Generated Email")
                .templateType(NotificationType.EMAIL)
                .category("BILLING")
                .subject("Bill Generated - Yarago Eye Hospital")
                .body("Dear {patientName},\n\nYour bill has been generated:\n\nBill Number: {billNumber}\nAmount: Rs.{amount}\n\nPlease visit the billing counter for payment.\n\nThank you,\nYarago Eye Hospital")
                .isActive(true)
                .build());

        log.info("All notification templates initialized successfully");
    }

    private void createTemplate(TemplateRequest request) {
        try {
            templateService.createTemplate(request);
            log.info("Created template: {}", request.getTemplateCode());
        } catch (Exception e) {
            log.error("Failed to create template {}: {}", request.getTemplateCode(), e.getMessage());
        }
    }
}
