package com.ck.ecommerce.service;

import java.util.List;

import com.ck.ecommerce.dto.AddCategoryRequest;
import com.ck.ecommerce.dto.CategoryCacheDto;
import com.ck.ecommerce.dto.DeleteCategoryRequest;

public interface CategoryService {

	CategoryCacheDto addCategory(AddCategoryRequest request);

    List<CategoryCacheDto> getCategories(String mobile);
    
    void deleteCategory(DeleteCategoryRequest request);

}