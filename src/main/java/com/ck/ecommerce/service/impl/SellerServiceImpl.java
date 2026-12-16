package com.ck.ecommerce.service.impl;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.SellerEnquiryRequest;
import com.ck.ecommerce.dto.SellerPaymentDetailsResponse;
import com.ck.ecommerce.dto.SellerRegistrationRequest;
import com.ck.ecommerce.entity.SellerDetails;
import com.ck.ecommerce.entity.SellerEnquiry;
import com.ck.ecommerce.entity.SellerMaster;
import com.ck.ecommerce.event.SellerEnquiryEvent;
import com.ck.ecommerce.repository.SellerDetailsRepository;
import com.ck.ecommerce.repository.SellerEnquiryRepository;
import com.ck.ecommerce.repository.SellerMasterRepository;
import com.ck.ecommerce.service.SellerImageUploadService;
import com.ck.ecommerce.service.SellerService;
import com.ck.ecommerce.util.ImageUtil;

@Service
public class SellerServiceImpl implements SellerService {

    private final SellerEnquiryRepository sellerEnquiryRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final JdbcTemplate jdbcTemplate;
    private final SellerImageUploadService imageUploadService;
    private final SellerDetailsRepository sellerDetailsRepository;
    private final SellerMasterRepository sellerMasterRepository;


    public SellerServiceImpl(
            SellerEnquiryRepository sellerEnquiryRepository,
            SellerDetailsRepository sellerDetailsRepository,
            ApplicationEventPublisher eventPublisher,
            JdbcTemplate jdbcTemplate,
            SellerImageUploadService imageUploadService,
            SellerMasterRepository sellerMasterRepository) {

        this.sellerEnquiryRepository = sellerEnquiryRepository;
        this.sellerDetailsRepository = sellerDetailsRepository;
        this.eventPublisher = eventPublisher;
        this.jdbcTemplate = jdbcTemplate;
        this.imageUploadService = imageUploadService;
        this.sellerMasterRepository = sellerMasterRepository;
    }

    @Override
    @Transactional
    public ApiResponse sellerEnquiry(SellerEnquiryRequest request) {

        // Validate mobile
        if (request.getMobile() == null ||
                request.getMobile().trim().isEmpty()) {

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
    
    @Override
    @Transactional
    public ApiResponse registerSeller(SellerRegistrationRequest request) {

        // 1. Validate mobile

        String mobile = request.getMobile();

        if (mobile == null || mobile.trim().isEmpty()) {
            return new ApiResponse(false, "Mobile number is required", mobile);
        }

        mobile = mobile.trim();

        // 2. Check seller exists in seller_master

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM seller_master WHERE mobile = ?",
                Integer.class,
                mobile
        );

        if (count == null || count == 0) {
            return new ApiResponse(
                    false,
                    "Seller mobile number not found",
                    null
            );
        }

        // 3. Validate mandatory fields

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

        // 4. At least one image required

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

            // 5. Validate and compress images

            byte[] personalPhoto = ImageUtil.validateAndCompress(
                    request.getPersonal_photo()
            );

            byte[] aadharFront = ImageUtil.validateAndCompress(
                    request.getAadhar_front_image()
            );

            byte[] aadharBack = ImageUtil.validateAndCompress(
                    request.getAadhar_back_image()
            );

            // 6. Save or update seller_details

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

            // Preserve existing URLs until new upload completes.
            // New URLs will be saved by a later callback if required.

            sellerDetailsRepository.save(details);

            // 7. Update seller_master status

            jdbcTemplate.update(
                    "UPDATE seller_master " +
                    "SET name = ?, seller_status = ? WHERE mobile = ?",
                    request.getFull_name().trim(),
                    "SELLER_PAYMENT_PENDING",
                    mobile
            );

            // 8. Trigger Google Apps Script asynchronously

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
                    "Seller registration failed: " + e.getMessage(), e
            );
        }
    }
    
    @Override
    @Transactional
    public ApiResponse updateSellerImageUrls(
            com.ck.ecommerce.dto.SellerImageCallbackRequest request) {

        if (isBlank(request.getMobile())) {
            return new ApiResponse(false, "Mobile is required", null);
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

        if (request.getPersonal_photo_url() != null &&
                !request.getPersonal_photo_url().isBlank()) {
            details.setPersonalPhotoUrl(request.getPersonal_photo_url());
        }

        if (request.getAadhar_front_image_url() != null &&
                !request.getAadhar_front_image_url().isBlank()) {
            details.setAadharFrontImageUrl(
                    request.getAadhar_front_image_url()
            );
        }

        if (request.getAadhar_back_image_url() != null &&
                !request.getAadhar_back_image_url().isBlank()) {
            details.setAadharBackImageUrl(
                    request.getAadhar_back_image_url()
            );
        }

        sellerDetailsRepository.save(details);

        return new ApiResponse(
                true,
                "Seller image URLs updated successfully",
                "SELLER_PAYMENT_PENDING"
        );
    }
    
    @Override
    public SellerPaymentDetailsResponse getSellerPaymentDetails(String mobile) {

        // First check mobile number exists
        SellerMaster seller = sellerMasterRepository.findById(mobile)
                .orElseThrow(() ->
                        new RuntimeException("Seller not found with mobile: " + mobile)
                );

        // Prepare response
        SellerPaymentDetailsResponse response =
                new SellerPaymentDetailsResponse();

        response.setMobile(seller.getMobile());
        response.setEmail(seller.getEmail());
        response.setName(seller.getName());
        response.setTotalProducts(seller.getTotalProducts());
        response.setRegistrationAmount(seller.getRegistrationAmount());
        response.setMonthlyPayableAmount(seller.getMonthlyPayableAmount());
        response.setTotalPayableAmount(seller.getTotalPayableAmount());

        return response;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean isPresent(
            org.springframework.web.multipart.MultipartFile file) {
        return file != null && !file.isEmpty();
    }
}