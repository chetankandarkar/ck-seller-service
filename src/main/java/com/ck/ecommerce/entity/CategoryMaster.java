package com.ck.ecommerce.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "category_master",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_seller_category",
            columnNames = {"seller_mobile", "category_name"}
        )
    }
)
@Getter
@Setter
public class CategoryMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "seller_mobile", nullable = false, length = 10)
    private String sellerMobile;

    @Column(name = "category_name", nullable = false, length = 150)
    private String categoryName;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}