package com.smartbiz.smartbiz_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionPlanRequest {

    @NotBlank(message = "Plan name is required")
    private String name;

    @NotNull(message = "Price is required")
    @PositiveOrZero(message = "Price cannot be negative")
    private Double price;

    @NotNull(message = "Max users is required")
    @PositiveOrZero(message = "Max users cannot be negative")
    private Integer maxUsers;

    @NotNull(message = "Max products is required")
    @PositiveOrZero(message = "Max products cannot be negative")
    private Integer maxProducts;

    // Options left out count as "no"; a plan is active unless told otherwise
    private Boolean aiEnabled;
    private Boolean advancedReports;
    private Boolean emailSupport;
    private Boolean prioritySupport;
    private Boolean active;

    @Size(max = 1000, message = "Description must be 1000 characters or less")
    private String description;
}
