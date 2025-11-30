package com.themealdbexplorer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for meal categories
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDto {
    private String name;
    private String thumbnail;
    private String description;
}
