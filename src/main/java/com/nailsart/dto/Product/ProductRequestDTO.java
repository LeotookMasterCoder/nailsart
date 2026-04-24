package com.nailsart.dto.Product;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProductRequestDTO {
    @NotBlank(message = "The name is required")
    @Size(min = 3, max = 50, message = "The name must be between 3 and 50 characters long")
    private String product_name;

    @NotNull(message = "The price is necessary")
    @Positive(message = "The price must be greater than 0")
    private Double price;

    @NotBlank(message = "Description is required")
    @Size(min = 3, max = 100, message = "The description should be between 3 and 100 characters.")
    private String description;

    @NotNull(message = "Stock is required")
    @Min(value = 0, message = "The stock cannot be negative.")
    private Integer stock;
}
