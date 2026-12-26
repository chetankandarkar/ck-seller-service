package com.ck.ecommerce.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.SellerEnquiryRequest;
import com.ck.ecommerce.dto.SellerImageCallbackRequest;
import com.ck.ecommerce.dto.SellerPasswordResetRequest;
import com.ck.ecommerce.dto.SellerPaymentConfirmationRequest;
import com.ck.ecommerce.dto.SellerPaymentConfirmationResponse;
import com.ck.ecommerce.dto.SellerPaymentDetailsResponse;
import com.ck.ecommerce.dto.SellerPaymentSubmitRequest;
import com.ck.ecommerce.dto.SellerPaymentSubmitResponse;
import com.ck.ecommerce.dto.SellerRegistrationRequest;
import com.ck.ecommerce.service.SellerService;

@RestController
public class SellerController {
	private final SellerService sellerService;

	public SellerController(SellerService sellerService) {
		this.sellerService = sellerService;
	}

	@PostMapping("/seller-enquiry")
	public ResponseEntity<ApiResponse<?>> sellerEnquiry(@RequestBody SellerEnquiryRequest request) {

		ApiResponse<?> response = sellerService.sellerEnquiry(request);

		if (!response.isStatus()) {

			HttpStatus httpStatus = response.getData() == null ? HttpStatus.BAD_REQUEST : HttpStatus.CONFLICT;

			return ResponseEntity.status(httpStatus).body(response);
		}

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
	
    @PostMapping(
            value = "/seller-registration",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
        )
        public ApiResponse<?> registerSeller(
                @ModelAttribute SellerRegistrationRequest request) {

            return sellerService.registerSeller(request);
    }
    
    @PostMapping("/seller-registration/images-callback")
    public ApiResponse<?> updateSellerImageUrls(
            @RequestBody SellerImageCallbackRequest request) {

        return sellerService.updateSellerImageUrls(request);
    }
    
    @GetMapping("/payment-details/{mobile}")
    public ResponseEntity<SellerPaymentDetailsResponse> getSellerPaymentDetails(
            @PathVariable String mobile) {

        SellerPaymentDetailsResponse response =
                sellerService.getSellerPaymentDetails(mobile);

        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/payment-submit")
    public ResponseEntity<SellerPaymentSubmitResponse> submitSellerPayment(
            @RequestBody SellerPaymentSubmitRequest request) {

        SellerPaymentSubmitResponse response =
                sellerService.submitSellerPayment(request);

        return ResponseEntity.ok(
        		response);
    }
    
    @PostMapping("/payment-confirmation")
    public ResponseEntity<SellerPaymentConfirmationResponse> confirmSellerPayment(
            @RequestBody SellerPaymentConfirmationRequest request) {

        SellerPaymentConfirmationResponse response =
                sellerService.confirmSellerPayment(request);

        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/checkShopNameAvailability")
    public ResponseEntity<ApiResponse<?>> checkShopNameAvailability(
            @RequestParam String shopName) {

    	ApiResponse<?> response =
                sellerService.checkShopNameAvailability(shopName);

        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/seller-password-reset")
    public ResponseEntity<ApiResponse<?>> resetSellerPassword(
            @RequestBody SellerPasswordResetRequest request) {

        return ResponseEntity.ok(
                sellerService.resetSellerPassword(request)
        );
    }
}