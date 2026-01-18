package com.ecommerce.productservice.dto;

import com.ecommerce.productservice.model.Product;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductListResponse {
    private List<Product> products;
    private PaginationInfo pagination;
}
