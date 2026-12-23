
package com.ck.ecommerce.service.impl;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ck.ecommerce.dto.Amount;
import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.SellerEnquiryRequest;
import com.ck.ecommerce.dto.SellerPaymentConfirmationRequest;
import com.ck.ecommerce.dto.SellerPaymentConfirmationResponse;
import com.ck.ecommerce.dto.SellerPaymentDetailsResponse;
import com.ck.ecommerce.dto.SellerPaymentGoogleScriptRequest;
import com.ck.ecommerce.dto.SellerPaymentSubmitRequest;
import com.ck.ecommerce.dto.SellerPaymentSubmitResponse;
import com.ck.ecommerce.dto.SellerRegistrationRequest;
import com.ck.ecommerce.entity.SellerDetails;
import com.ck.ecommerce.entity.SellerEnquiry;
import com.ck.ecommerce.entity.SellerMaster;
import com.ck.ecommerce.entity.SellerPaymentHistory;
import com.ck.ecommerce.enums.SellerLoginStatus;
import com.ck.ecommerce.enums.SellerPaymentStatus;
import com.ck.ecommerce.event.SellerEnquiryEvent;
import com.ck.ecommerce.repository.SellerDetailsRepository;
import com.ck.ecommerce.repository.SellerEnquiryRepository;
import com.ck.ecommerce.repository.SellerMasterRepository;
import com.ck.ecommerce.repository.SellerPaymentHistoryRepository;
import com.ck.ecommerce.service.SellerImageUploadService;
import com.ck.ecommerce.service.SellerPaymentNotificationService;
import com.ck.ecommerce.service.SellerService;
import com.ck.ecommerce.util.ImageUtil;

@Service
public class SellerServiceImpl implements SellerService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final DateTimeFormatter PAYMENT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyMMddHHmmss");

    private final SellerEnquiryRepository sellerEnquiryRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final SellerImageUploadService imageUploadService;
    private final SellerDetailsRepository sellerDetailsRepository;
    private final SellerMasterRepository sellerMasterRepository;
    private final SellerPaymentHistoryRepository sellerPaymentHistoryRepository;
    private final SellerPaymentNotificationService sellerPaymentNotificationService;

    @Value("${seller.payment.admin-upi-id}")
    private String adminUpiId;

    public SellerServiceImpl(
            SellerEnquiryRepository sellerEnquiryRepository,
            SellerDetailsRepository sellerDetailsRepository,
            ApplicationEventPublisher eventPublisher,
            SellerImageUploadService imageUploadService,
            SellerMasterRepository sellerMasterRepository,
            SellerPaymentHistoryRepository sellerPaymentHistoryRepository,
            SellerPaymentNotificationService sellerPaymentNotificationService) {

        this.sellerEnquiryRepository = sellerEnquiryRepository;
        this.sellerDetailsRepository = sellerDetailsRepository;
        this.eventPublisher = eventPublisher;
        this.imageUploadService = imageUploadService;
        this.sellerMasterRepository = sellerMasterRepository;
        this.sellerPaymentHistoryRepository = sellerPaymentHistoryRepository;
        this.sellerPaymentNotificationService = sellerPaymentNotificationService;
    }

    // =========================================================
    // SELLER ENQUIRY
    // =========================================================

    @Override
    @Transactional
    public ApiResponse sellerEnquiry(SellerEnquiryRequest request) {

        if (request == null || isBlank(request.getMobile())) {
            return new ApiResponse(
                    false,
                    "Mobile number is required",
                    null
            );
        }

        String mobile = request.getMobile().trim();

        // Check existing enquiry
        SellerEnquiry existingEnquiry =
                sellerEnquiryRepository.findById(mobile).orElse(null);

        if (existingEnquiry != null) {

            String sellerStatus = existingEnquiry.getEnquiryStatus();

            String message;

            switch (sellerStatus) {

                case "NEW":
                    message = "Seller enquiry already submitted";
                    break;

                case "ONBOARDED":
                    message = "Seller already onboarded";
                    break;

                case "REJECTED":
                    message = "Your previous seller enquiry was rejected";
                    break;

                case "IN_PROCESS":
                    message = "Your seller enquiry is already in process";
                    break;

                default:
                    message = "Seller enquiry already exists";
            }

            return new ApiResponse(false, message, sellerStatus);
        }

        // Save seller enquiry
        SellerEnquiry enquiry = new SellerEnquiry();

        enquiry.setName(request.getName());
        enquiry.setMobile(mobile);
        enquiry.setEmail(request.getEmail());
        enquiry.setLocation(request.getLocation());
        enquiry.setDescription(request.getDescription());
        enquiry.setEnquiryStatus("NEW");

        SellerEnquiry savedEnquiry =
                sellerEnquiryRepository.save(enquiry);

        // Publish event after saving
        SellerEnquiryEvent event = new SellerEnquiryEvent(
                savedEnquiry.getName(),
                savedEnquiry.getMobile(),
                savedEnquiry.getEmail(),
                savedEnquiry.getLocation(),
                savedEnquiry.getDescription()
        );

        eventPublisher.publishEvent(event);

        return new ApiResponse(
                true,
                "Seller enquiry submitted successfully",
                "NEW"
        );
    }

    // =========================================================
    // SELLER REGISTRATION
    // =========================================================

    @Override
    @Transactional
    public ApiResponse registerSeller(SellerRegistrationRequest request) {

        // 1. Validate mobile
        if (request == null || isBlank(request.getMobile())) {
            return new ApiResponse(
                    false,
                    "Mobile number is required",
                    null
            );
        }

        String mobile = request.getMobile().trim();

        // 2. Check seller exists in seller_master using JPA
        SellerMaster seller = sellerMasterRepository.findById(mobile)
                .orElse(null);

        if (seller == null) {
            return new ApiResponse(
                    false,
                    "Seller mobile number not found",
                    null
            );
        }

        // 3. Validate shop name
        if (isBlank(request.getShop_name())) {
            return new ApiResponse(
                    false,
                    "Shop name is required",
                    null
            );
        }

        String shopName = request.getShop_name().trim();

        // Allow only alphabets, numbers and spaces
        if (!shopName.matches("^[a-zA-Z0-9]+( +[a-zA-Z0-9]+)*$")) {
            return new ApiResponse(
                    false,
                    "Shop name can contain only letters, numbers and spaces",
                    null
            );
        }

        // Replace multiple middle spaces with a single hyphen
        shopName = shopName.replaceAll(" +", "-");

        // Maximum shop name length
        if (shopName.length() > 150) {
            return new ApiResponse(
                    false,
                    "Shop name cannot exceed 150 characters",
                    null
            );
        }

        // 4. Check duplicate shop name
        boolean shopNameExists =
                sellerMasterRepository.existsByShopNameIgnoreCaseAndMobileNot(
                        shopName,
                        mobile
                );

        if (shopNameExists) {
            return new ApiResponse(
                    false,
                    "Shop name already exists. Please choose another shop name",
                    null
            );
        }

        // 5. Validate mandatory fields
        if (isBlank(request.getFull_name()) ||
                isBlank(request.getEmail()) ||
                isBlank(request.getAddress_line1()) ||
                isBlank(request.getCity()) ||
                isBlank(request.getState()) ||
                isBlank(request.getCountry()) ||
                isBlank(request.getPincode())) {

            return new ApiResponse(
                    false,
                    "Full name, email, address line 1, city, state, country and pincode are required",
                    null
            );
        }

        // 6. At least one image required
        boolean hasPersonal = isPresent(request.getPersonal_photo());
        boolean hasFront = isPresent(request.getAadhar_front_image());
        boolean hasBack = isPresent(request.getAadhar_back_image());

        if (!hasPersonal && !hasFront && !hasBack) {
            return new ApiResponse(
                    false,
                    "At least one image is required",
                    null
            );
        }

        try {

            // 7. Validate and compress images
            byte[] personalPhoto = hasPersonal
                    ? ImageUtil.validateAndCompress(request.getPersonal_photo())
                    : null;

            byte[] aadharFront = hasFront
                    ? ImageUtil.validateAndCompress(request.getAadhar_front_image())
                    : null;

            byte[] aadharBack = hasBack
                    ? ImageUtil.validateAndCompress(request.getAadhar_back_image())
                    : null;

            // 8. Save or update seller_details
            SellerDetails details = sellerDetailsRepository
                    .findById(mobile)
                    .orElseGet(SellerDetails::new);

            details.setMobile(mobile);
            details.setFullName(request.getFull_name().trim());
            details.setEmail(request.getEmail().trim());

            details.setAddressLine1(request.getAddress_line1().trim());

            details.setAddressLine2(
                    request.getAddress_line2() == null
                            ? null
                            : request.getAddress_line2().trim()
            );

            details.setCity(request.getCity().trim());
            details.setState(request.getState().trim());
            details.setCountry(request.getCountry().trim());
            details.setPincode(request.getPincode().trim());

            // Preserve existing image URLs.
            // Callback will update URLs after Google Drive upload.
            sellerDetailsRepository.save(details);

            // 9. Update seller_master using JPA
            seller.setName(request.getFull_name().trim());
            seller.setShopName(shopName);
            seller.setSellerStatus("SELLER_PAYMENT_PENDING");

            sellerMasterRepository.save(seller);

            // 10. Trigger Google Apps Script image upload
            imageUploadService.uploadImages(
                    mobile,
                    request.getFull_name().trim(),
                    personalPhoto,
                    aadharFront,
                    aadharBack
            );

            return new ApiResponse(
                    true,
                    "Seller registration submitted successfully",
                    "SELLER_PAYMENT_PENDING"
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Seller registration failed: " + e.getMessage(),
                    e
            );
        }
    }

    // =========================================================
    // UPDATE SELLER IMAGE URLS
    // =========================================================

    @Override
    @Transactional
    public ApiResponse updateSellerImageUrls(
            com.ck.ecommerce.dto.SellerImageCallbackRequest request) {

        if (request == null || isBlank(request.getMobile())) {
            return new ApiResponse(
                    false,
                    "Mobile is required",
                    null
            );
        }

        SellerDetails details = sellerDetailsRepository
                .findById(request.getMobile().trim())
                .orElse(null);

        if (details == null) {
            return new ApiResponse(
                    false,
                    "Seller details not found",
                    null
            );
        }

        if (!isBlank(request.getPersonal_photo_url())) {
            details.setPersonalPhotoUrl(
                    request.getPersonal_photo_url().trim()
            );
        }

        if (!isBlank(request.getAadhar_front_image_url())) {
            details.setAadharFrontImageUrl(
                    request.getAadhar_front_image_url().trim()
            );
        }

        if (!isBlank(request.getAadhar_back_image_url())) {
            details.setAadharBackImageUrl(
                    request.getAadhar_back_image_url().trim()
            );
        }

        sellerDetailsRepository.save(details);

        return new ApiResponse(
                true,
                "Seller image URLs updated successfully",
                "SELLER_PAYMENT_PENDING"
        );
    }

    // =========================================================
    // GET SELLER PAYMENT DETAILS
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public SellerPaymentDetailsResponse getSellerPaymentDetails(String mobile) {

        if (isBlank(mobile)) {
            throw new IllegalArgumentException("Mobile number is required");
        }

        SellerMaster seller = sellerMasterRepository.findById(mobile.trim())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Seller mobile number not found"
                        )
                );

        SellerPaymentDetailsResponse response =
                new SellerPaymentDetailsResponse();

        response.setMobile(seller.getMobile());
        response.setEmail(seller.getEmail());
        response.setName(seller.getName());
        response.setTotalProducts(seller.getTotalProducts());
        response.setRegistrationAmount(seller.getRegistrationAmount());
        response.setMonthlyPayableAmount(seller.getMonthlyPayableAmount());
        response.setTopUpAmount(seller.getTopupAmount());
        response.setTotalPayableAmount(seller.getTotalPayableAmount());

        return response;
    }

    // =========================================================
    // SUBMIT SELLER PAYMENT
    // =========================================================

    @Override
    @Transactional
    public SellerPaymentSubmitResponse submitSellerPayment(
            SellerPaymentSubmitRequest request) {

        // 1. Validate mobile
        if (request == null || isBlank(request.getMobile())) {
            throw new IllegalArgumentException(
                    "Mobile number is required"
            );
        }

        String mobile = request.getMobile().trim();

        // 2. Validate amount object
        if (request.getAmount() == null) {
            throw new IllegalArgumentException(
                    "Amount details are required"
            );
        }

        Amount amount = request.getAmount();

        if (amount.getRegistration_amount() == null ||
                amount.getMonthly_amount() == null ||
                amount.getTopup_amount() == null ||
                amount.getTotal_amount() == null) {

            throw new IllegalArgumentException(
                    "All payment amount fields are required"
            );
        }

        // 3. Validate amount values
        if (amount.getRegistration_amount().signum() < 0 ||
                amount.getMonthly_amount().signum() < 0 ||
                amount.getTopup_amount().signum() < 0 ||
                amount.getTotal_amount().signum() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid payment amount values"
            );
        }

        // 4. Validate total amount
        BigDecimal calculatedTotal = amount.getRegistration_amount()
                .add(amount.getMonthly_amount())
                .add(amount.getTopup_amount());

        if (calculatedTotal.compareTo(amount.getTotal_amount()) != 0) {
            throw new IllegalArgumentException(
                    "Total amount does not match the sum of payment amounts"
            );
        }

        // 5. Validate payment status
        if (isBlank(request.getPayment_status())) {
            throw new IllegalArgumentException(
                    "Payment status is required"
            );
        }

        SellerPaymentStatus paymentStatus;

        try {
            paymentStatus = SellerPaymentStatus.valueOf(
                    request.getPayment_status().trim().toUpperCase()
            );
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid payment status"
            );
        }

        // 6. Check seller exists
        SellerMaster seller = sellerMasterRepository.findById(mobile)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Seller mobile number not found"
                        )
                );

        // 7. Determine seller status
        String sellerStatus;

        if (paymentStatus == SellerPaymentStatus.TOPUP_PAYMENT) {

            sellerStatus = SellerLoginStatus
                    .TOPUP_AMOUNT_CONFIRMATION_PENDING
                    .getSellerStatus();

        } else {

            sellerStatus = SellerLoginStatus
                    .PAYMENT_CONFIRMATION_PENDING
                    .getSellerStatus();
        }

        // 8. Update seller_master
        LocalDateTime now = LocalDateTime.now();

        seller.setSellerStatus(sellerStatus);

        sellerMasterRepository.save(seller);

        // 9. Generate payment ID
        String paymentId = "CK"
                + now.format(PAYMENT_DATE_FORMAT)
                + String.format("%02d", SECURE_RANDOM.nextInt(100));

        // 10. Insert seller_payment_history
        SellerPaymentHistory history = new SellerPaymentHistory();

        history.setPaymentId(paymentId);
        history.setMobile(seller.getMobile());
        history.setName(seller.getName());
        history.setEmail(seller.getEmail());
        history.setDescription(paymentStatus.name());

        history.setRegistrationAmount(amount.getRegistration_amount());
        history.setMonthlyAmount(amount.getMonthly_amount());
        history.setTopupAmount(amount.getTopup_amount());
        history.setTotalAmount(amount.getTotal_amount());

        history.setPaymentDate(now);
        history.setAdminConfirmation("PENDING");

        sellerPaymentHistoryRepository.save(history);

        // 11. Return response
        return new SellerPaymentSubmitResponse(
                paymentId,
                seller.getMobile(),
                amount,
                sellerStatus,
                adminUpiId
        );
    }

    // =========================================================
    // CONFIRM SELLER PAYMENT
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public SellerPaymentConfirmationResponse confirmSellerPayment(
            SellerPaymentConfirmationRequest request) {

        // 1. Validate request
        if (request == null || isBlank(request.getMobile())) {
            throw new IllegalArgumentException(
                    "Mobile number is required"
            );
        }

        if (isBlank(request.getPaymentId())) {
            throw new IllegalArgumentException(
                    "Payment ID is required"
            );
        }

        String mobile = request.getMobile().trim();
        String paymentId = request.getPaymentId().trim();

        // 2. Check seller mobile exists
        SellerMaster seller = sellerMasterRepository.findById(mobile)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Seller mobile number not found"
                        )
                );

        // 3. Find payment history using payment ID and mobile
        SellerPaymentHistory history =
                sellerPaymentHistoryRepository
                        .findByPaymentIdAndMobile(paymentId, mobile)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Payment ID not found"
                                )
                        );

        // 4. Prepare response
        SellerPaymentConfirmationResponse response =
                new SellerPaymentConfirmationResponse();

        response.setMobile(history.getMobile());
        response.setName(history.getName());
        response.setEmail(history.getEmail());
        response.setPaymentId(history.getPaymentId());
        response.setDescription(history.getDescription());

        response.setRegistrationAmount(history.getRegistrationAmount());
        response.setMonthlyAmount(history.getMonthlyAmount());
        response.setTopupAmount(history.getTopupAmount());
        response.setTotalAmount(history.getTotalAmount());

        response.setPaymentDate(history.getPaymentDate());
        response.setAdminConfirmation(history.getAdminConfirmation());

        // 5. Prepare Google Script notification
        SellerPaymentGoogleScriptRequest googleRequest =
                new SellerPaymentGoogleScriptRequest(
                        seller.getMobile(),
                        seller.getEmail(),
                        seller.getName(),
                        history.getPaymentId(),
                        history.getTotalAmount()
                );

        // 6. Trigger asynchronous notification
        sellerPaymentNotificationService.sendPaymentNotification(
                googleRequest
        );

        return response;
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse checkShopNameAvailability(String shopName) {

        if (isBlank(shopName)) {
            return new ApiResponse(
                    false,
                    "Shop name is required",
                    null
            );
        }

        // Trim leading and trailing spaces
        shopName = shopName.trim();

        // Validate allowed characters
        if (!shopName.matches("^[a-zA-Z0-9]+( +[a-zA-Z0-9]+)*$")) {
            return new ApiResponse(
                    false,
                    "Shop name can contain only letters, numbers and spaces",
                    null
            );
        }

        // Normalize shop name
        shopName = shopName.replaceAll(" +", "-");

        if (shopName.length() > 150) {
            return new ApiResponse(
                    false,
                    "Shop name cannot exceed 150 characters",
                    null
            );
        }

        // Check existing shop name
        boolean exists =
                sellerMasterRepository.existsByShopNameIgnoreCase(shopName);

        if (exists) {
            return new ApiResponse(
                    false,
                    "Shop name is already taken",
                    null
            );
        }

        return new ApiResponse(
                true,
                "Shop name is available",
                shopName
        );
    }

    // =========================================================
    // COMMON HELPER METHODS
    // =========================================================

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean isPresent(
            org.springframework.web.multipart.MultipartFile file) {

        return file != null && !file.isEmpty();
    }
}
