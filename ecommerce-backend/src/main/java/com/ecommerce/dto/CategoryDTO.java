package com.ecommerce.dto;

import lombok.*;
import java.time.LocalDateTime;
import com.ecommerce.entity.Category;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryDTO {
    private Long id;
    private String name;
    private String description;
    private String iconUrl;
    private Category.CategoryStatus status;
    private LocalDateTime createdAt;
}