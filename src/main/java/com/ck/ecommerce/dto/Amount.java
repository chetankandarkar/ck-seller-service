package com.ck.ecommerce.dto;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class Amount {

    private BigDecimal registration_amount;

    private BigDecimal monthly_amount;

    private BigDecimal topup_amount;
    
    private BigDecimal additional_amount;

    private BigDecimal total_amount;
}