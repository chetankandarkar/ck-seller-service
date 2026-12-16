
package com.ck.ecommerce.service.impl;

import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.SellerOnboardRequest;
import com.ck.ecommerce.entity.SellerEnquiry;
import com.ck.ecommerce.entity.SellerMaster;
import com.ck.ecommerce.event.SellerOnboardEvent;
import com.ck.ecommerce.repository.SellerEnquiryRepository;
import com.ck.ecommerce.repository.SellerMasterRepository;
import com.ck.ecommerce.service.AdminService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;

@Service
public class AdminServiceImpl implements AdminService {

    private final SellerEnquiryRepository enquiryRepository;
    private final SellerMasterRepository sellerMasterRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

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
            ApplicationEventPublisher eventPublisher) {

        this.enquiryRepository = enquiryRepository;
        this.sellerMasterRepository = sellerMasterRepository;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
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
}
