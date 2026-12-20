
package com.ck.ecommerce.service.impl;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ck.ecommerce.dto.AdminPaymentDetailsResponse;
import com.ck.ecommerce.dto.AdminPaymentRequest;
import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.SellerOnboardRequest;
import com.ck.ecommerce.entity.SellerEnquiry;
import com.ck.ecommerce.entity.SellerMaster;
import com.ck.ecommerce.entity.SellerPaymentHistory;
import com.ck.ecommerce.event.SellerOnboardEvent;
import com.ck.ecommerce.repository.SellerEnquiryRepository;
import com.ck.ecommerce.repository.SellerMasterRepository;
import com.ck.ecommerce.repository.SellerPaymentHistoryRepository;
import com.ck.ecommerce.service.AdminService;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Service
public class AdminServiceImpl implements AdminService {

    private final SellerEnquiryRepository enquiryRepository;
    private final SellerMasterRepository sellerMasterRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;
    private final SellerPaymentHistoryRepository sellerPaymentHistoryRepository;
    private final ObjectMapper objectMapper;

    @Value("${seller.registration.amount}")
    private BigDecimal registrationAmount;

    @Value("${seller.product.price}")
    private BigDecimal productPrice;

    @Value("${ck.ecommerce.app.url}")
    private String ecommerceUrl;

    private static final String CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private static final SecureRandom RANDOM = new SecureRandom();

    public AdminServiceImpl(
            SellerEnquiryRepository enquiryRepository,
            SellerMasterRepository sellerMasterRepository,
            PasswordEncoder passwordEncoder,
            ApplicationEventPublisher eventPublisher,
            SellerPaymentHistoryRepository sellerPaymentHistoryRepository,
            ObjectMapper objectMapper) {

        this.enquiryRepository = enquiryRepository;
        this.sellerMasterRepository = sellerMasterRepository;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
        this.sellerPaymentHistoryRepository = sellerPaymentHistoryRepository;
		this.objectMapper = new ObjectMapper();
    }

    @Override
    @Transactional
    public ApiResponse sellerOnboard(SellerOnboardRequest request) {

        // 1. Validate mobile number
        if (request.mobile() == null || request.mobile().isBlank()) {
            return new ApiResponse(
                    false,
                    "Mobile number is required",
                    null
            );
        }

        // 2. Validate total products
        if (request.totalProducts() == null || request.totalProducts() < 0) {
            return new ApiResponse(
                    false,
                    "Invalid total products",
                    null
            );
        }

        String mobile = request.mobile().trim();

        // 3. Check seller already exists
        if (sellerMasterRepository.existsById(mobile)) {
            return new ApiResponse(
                    false,
                    "Seller already onboarded",
                    null
            );
        }

        // 4. Find seller enquiry
        SellerEnquiry enquiry = enquiryRepository.findById(mobile)
                .orElse(null);

        if (enquiry == null) {
            return new ApiResponse(
                    false,
                    "Seller enquiry not found",
                    null
            );
        }

        // 5. Fetch seller information
        String name = enquiry.getName();

        String email = enquiry.getEmail() == null
                ? ""
                : enquiry.getEmail().trim();

        // 6. Generate 8-character alphanumeric password
        String temporaryPassword = generatePassword();

        // 7. Calculate monthly payable amount
        BigDecimal monthlyAmount = productPrice.multiply(
                BigDecimal.valueOf(request.totalProducts())
        );

        // 8. Calculate total payable amount
        BigDecimal totalPayableAmount =
                registrationAmount.add(monthlyAmount);

        // 9. Create seller master record
        SellerMaster seller = new SellerMaster();

        seller.setMobile(mobile);
        seller.setName(name);
        seller.setEmail(email);

        // Store encrypted password
        seller.setPasswordHash(
                passwordEncoder.encode(temporaryPassword)
        );

        seller.setTotalProducts(request.totalProducts());
        seller.setRegistrationAmount(registrationAmount);
        seller.setMonthlyPayableAmount(monthlyAmount);
        seller.setTotalPayableAmount(totalPayableAmount);
        seller.setSellerStatus("NEW_SELLER");

        // 10. Save seller in database
        SellerMaster savedSeller =
                sellerMasterRepository.save(seller);

        // 11. Update seller enquiry status
        enquiry.setEnquiryStatus("ONBOARDED");

        enquiryRepository.save(enquiry);

        // 12. Publish email event
        // Listener executes asynchronously AFTER transaction commit
        SellerOnboardEvent event = new SellerOnboardEvent(
                savedSeller.getName(),
                savedSeller.getMobile(),
                savedSeller.getEmail(),
                temporaryPassword,
                savedSeller.getTotalProducts(),
                savedSeller.getRegistrationAmount(),
                savedSeller.getMonthlyPayableAmount(),
                savedSeller.getTotalPayableAmount(),
                ecommerceUrl
        );

        eventPublisher.publishEvent(event);

        // 13. Return success response
        return new ApiResponse(
                true,
                "Seller onboarded successfully",
                temporaryPassword
        );
    }

    // Generate random 8-character alphanumeric password
    private String generatePassword() {

        StringBuilder password = new StringBuilder(8);

        for (int i = 0; i < 8; i++) {

            int index = RANDOM.nextInt(CHARACTERS.length());

            password.append(CHARACTERS.charAt(index));
        }

        return password.toString();
    }
    
    @Override
    @Transactional(readOnly = true)
    public AdminPaymentDetailsResponse getPaymentDetails(
            AdminPaymentRequest request) {

        // 1. Validate payment ID
        if (request == null ||
                request.getPaymentId() == null ||
                request.getPaymentId().trim().isEmpty()) {

            throw new IllegalArgumentException("Payment ID is required");
        }

        String paymentId = request.getPaymentId().trim();

        // 2. Check payment ID
        SellerPaymentHistory history =
                sellerPaymentHistoryRepository.findByPaymentId(paymentId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Payment ID not found"));

        // 3. Get seller details
        SellerMaster seller = sellerMasterRepository.findById(history.getMobile())
                .orElseThrow(() ->
                        new IllegalArgumentException("Seller mobile number not found"));

        // 4. Prepare response
        AdminPaymentDetailsResponse response =
                new AdminPaymentDetailsResponse();

        // Payment history details
        response.setPaymentId(history.getPaymentId());
        response.setMobile(history.getMobile());
        response.setName(history.getName());
        response.setEmail(history.getEmail());
        response.setDescription(history.getDescription());

        response.setRegistrationAmount(history.getRegistrationAmount());
        response.setMonthlyAmount(history.getMonthlyAmount());
        response.setTopupAmount(history.getTopupAmount());
        response.setTotalAmount(history.getTotalAmount());

        response.setPaymentDate(history.getPaymentDate());
        response.setAdminConfirmation(history.getAdminConfirmation());

        // Seller master details
        response.setTotalProducts(seller.getTotalProducts());
        response.setTotalPayableAmount(seller.getTotalPayableAmount());
        response.setLastPaymentDate(seller.getLastPaymentDate());
        response.setPlanExpiryDate(seller.getPlanExpiryDate());
        response.setSellerStatus(seller.getSellerStatus());

        return response;
    }
    
    @Override
    @Transactional
    public String approvePayment(AdminPaymentRequest request) {

        // 1. Validate payment ID
        if (request == null ||
                request.getPaymentId() == null ||
                request.getPaymentId().trim().isEmpty()) {

            throw new IllegalArgumentException("Payment ID is required");
        }

        String paymentId = request.getPaymentId().trim();

        // 2. Find payment history
        SellerPaymentHistory history =
                sellerPaymentHistoryRepository.findByPaymentId(paymentId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Payment ID not found"));

        // 3. Check payment confirmation status
        if ("APPROVED".equalsIgnoreCase(history.getAdminConfirmation())) {
            throw new IllegalArgumentException("Payment is already approved");
        }

        // 4. Find seller
        SellerMaster seller = sellerMasterRepository.findById(history.getMobile())
                .orElseThrow(() ->
                        new IllegalArgumentException("Seller mobile number not found"));

        // 5. Get payment details
        String description = history.getDescription();

        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment description is missing");
        }

        LocalDateTime paymentDate = history.getPaymentDate();

        if (paymentDate == null) {
            throw new IllegalArgumentException("Payment date is missing");
        }

        // 6. Calculate plan expiry date
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));

        LocalDateTime currentExpiry = seller.getPlanExpiryDate();

        LocalDateTime newExpiry = currentExpiry;

        switch (description.trim().toUpperCase()) {

            case "NEW_SELLER_PAYMENT":

                // 30 days including today
                newExpiry = today.plusDays(29).atTime(LocalTime.MAX);
                break;

            case "MONTHLY_PAYMENT":

                if (currentExpiry != null &&
                        !currentExpiry.toLocalDate().isBefore(today)) {

                    // Existing expiry is today or in future
                    newExpiry = currentExpiry.toLocalDate()
                            .plusDays(30)
                            .atTime(LocalTime.MAX);

                } else {

                    // Expired or no existing expiry
                    newExpiry = today.plusDays(29).atTime(LocalTime.MAX);
                }
                break;

            case "QUATERLY_PAYMENT":

                if (currentExpiry != null &&
                        !currentExpiry.toLocalDate().isBefore(today)) {

                    newExpiry = currentExpiry.toLocalDate()
                            .plusDays(90)
                            .atTime(LocalTime.MAX);

                } else {

                    newExpiry = today.plusDays(89).atTime(LocalTime.MAX);
                }
                break;

            case "YEARLY_PAYMENT":

                if (currentExpiry != null &&
                        !currentExpiry.toLocalDate().isBefore(today)) {

                    newExpiry = currentExpiry.toLocalDate()
                            .plusDays(365)
                            .atTime(LocalTime.MAX);

                } else {

                    newExpiry = today.plusDays(364).atTime(LocalTime.MAX);
                }
                break;

            case "TOPUP_PAYMENT":

                // Do not change plan expiry date
                break;

            default:

                throw new IllegalArgumentException(
                        "Invalid payment description: " + description);
        }

        // 7. Update seller master
        if (!"TOPUP_PAYMENT".equalsIgnoreCase(description.trim())) {
            seller.setPlanExpiryDate(newExpiry);
        }

        seller.setLastPaymentDate(paymentDate);
        seller.setSellerStatus("ACTIVE");


        // 8. Update payment history
        history.setAdminConfirmation("APPROVED");
        
        updatePaymentHistory(seller);
        
     // 7. Update seller payment balances

        BigDecimal zero = BigDecimal.ZERO;

        BigDecimal registrationAmount =
                history.getRegistrationAmount() != null
                        ? history.getRegistrationAmount() : zero;

        BigDecimal monthlyAmount =
                history.getMonthlyAmount() != null
                        ? history.getMonthlyAmount() : zero;

        BigDecimal topupAmount =
                history.getTopupAmount() != null
                        ? history.getTopupAmount() : zero;

        BigDecimal totalAmount =
                history.getTotalAmount() != null
                        ? history.getTotalAmount() : zero;

        BigDecimal existingRegistrationAmount =
                seller.getRegistrationAmount() != null
                        ? seller.getRegistrationAmount() : zero;

        BigDecimal existingMonthlyAmount =
                seller.getMonthlyPayableAmount() != null
                        ? seller.getMonthlyPayableAmount() : zero;

        BigDecimal existingTopupAmount =
                seller.getTopupAmount() != null
                        ? seller.getTopupAmount() : zero;

        BigDecimal existingTotalPayableAmount =
                seller.getTotalPayableAmount() != null
                        ? seller.getTotalPayableAmount() : zero;

        switch (description.trim().toUpperCase()) {

            case "NEW_SELLER_PAYMENT":

                seller.setRegistrationAmount(
                        existingRegistrationAmount.subtract(registrationAmount)
                );

                seller.setMonthlyPayableAmount(
                        existingMonthlyAmount.subtract(
                                totalAmount.subtract(registrationAmount)
                        )
                );

                seller.setTotalPayableAmount(
                        existingTotalPayableAmount.subtract(totalAmount)
                );

                break;

            case "MONTHLY_PAYMENT":

                seller.setRegistrationAmount(zero);

                seller.setMonthlyPayableAmount(
                        existingMonthlyAmount.subtract(monthlyAmount)
                );

                seller.setTotalPayableAmount(
                        existingTotalPayableAmount.subtract(totalAmount)
                );

                break;

            case "QUATERLY_PAYMENT":
            case "YEARLY_PAYMENT":

                seller.setRegistrationAmount(zero);
                seller.setMonthlyPayableAmount(zero);
                seller.setTotalPayableAmount(zero);

                break;

            case "TOPUP_PAYMENT":

                seller.setTopupAmount(
                        existingTopupAmount.subtract(topupAmount)
                );

                break;

            default:
                throw new IllegalArgumentException(
                        "Invalid payment description: " + description);
        }

        sellerMasterRepository.save(seller);
        sellerPaymentHistoryRepository.save(history);

        return "Payment approved successfully";
    }
    
    private void updatePaymentHistory(SellerMaster seller) {

        try {

            LinkedHashMap<String, String> paymentHistoryMap =
                    new LinkedHashMap<>();

            // 1. Read existing payment history
            if (seller.getPaymentHistory() != null
                    && !seller.getPaymentHistory().isBlank()) {

                Map<?, ?> existingHistory = objectMapper.readValue(
                        seller.getPaymentHistory(),
                        Map.class
                );

                existingHistory.forEach((key, value) ->
                        paymentHistoryMap.put(
                                String.valueOf(key),
                                String.valueOf(value)
                        )
                );
            }

            // 2. Capture existing seller_master amounts BEFORE deduction
            Map<String, Object> amountDetails = new LinkedHashMap<>();

            amountDetails.put(
                    "registration_amount",
                    seller.getRegistrationAmount()
            );

            amountDetails.put(
                    "monthly_payable_amount",
                    seller.getMonthlyPayableAmount()
            );

            amountDetails.put(
                    "topup_amount",
                    seller.getTopupAmount()
            );

            amountDetails.put(
                    "total_payable_amount",
                    seller.getTotalPayableAmount()
            );

            // 3. Convert amount details into JSON string
            String amountJson = objectMapper.writeValueAsString(amountDetails);

            // 4. Generate timestamp key
            String timestamp = LocalDateTime.now(
                    ZoneId.of("Asia/Kolkata")
            ).toString();

            // 5. Add new record
            paymentHistoryMap.put(timestamp, amountJson);

            // 6. Sort timestamp DESC (latest first)
            LinkedHashMap<String, String> sortedHistory =
                    new LinkedHashMap<>();

            paymentHistoryMap.entrySet()
                    .stream()
                    .sorted(
                            Map.Entry.<String, String>comparingByKey()
                                    .reversed()
                    )
                    .forEach(entry ->
                            sortedHistory.put(
                                    entry.getKey(),
                                    entry.getValue()
                            )
                    );

            // 7. Keep only latest 10 records
            while (sortedHistory.size() > 10) {

                Iterator<String> iterator =
                        sortedHistory.keySet().iterator();

                if (iterator.hasNext()) {
                    iterator.next();
                    iterator.remove();
                }
            }

            // 8. Save updated JSON string
            seller.setPaymentHistory(
                    objectMapper.writeValueAsString(sortedHistory)
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to update seller payment history", e
            );
        }
    }
}
