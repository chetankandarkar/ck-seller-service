package com.ck.ecommerce.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.ck.ecommerce.dto.AddCategoryRequest;
import com.ck.ecommerce.dto.ApiResponse;
import com.ck.ecommerce.dto.CategoryCacheDto;
import com.ck.ecommerce.dto.DeleteCategoryRequest;
import com.ck.ecommerce.service.CategoryService;
import com.ck.ecommerce.util.JwtValidationUtil;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/category")
public class CategoryController {

    private final CategoryService categoryService;
	private final JwtValidationUtil jwtValidationUtil;

    @PostMapping("/add-category")
    public ResponseEntity<ApiResponse<CategoryCacheDto>> addCategory(
            @RequestBody AddCategoryRequest request, @AuthenticationPrincipal Jwt jwt) {
    	
    	jwtValidationUtil.validateSellerMobile(jwt, request.mobile());


        CategoryCacheDto category = categoryService.addCategory(request);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Category added successfully", category)
        );
    }

    @GetMapping("/get-category")
    public ResponseEntity<ApiResponse<List<CategoryCacheDto>>> getCategory(
            @RequestParam String mobile) {

        List<CategoryCacheDto> categories =
                categoryService.getCategories(mobile);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Categories fetched successfully", categories)
        );
    }

    @PostMapping("/delete-category")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @RequestBody DeleteCategoryRequest request, @AuthenticationPrincipal Jwt jwt) {
    	
    	jwtValidationUtil.validateSellerMobile(jwt, request.mobile());

        categoryService.deleteCategory(request);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Category deleted successfully", null)
        );
    }
}