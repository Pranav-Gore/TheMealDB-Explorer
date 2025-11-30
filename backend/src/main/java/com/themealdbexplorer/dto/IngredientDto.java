package com.themealdbexplorer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for representing an ingredient with its measurement
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IngredientDto {
    private String name;
    private String measure;
}
