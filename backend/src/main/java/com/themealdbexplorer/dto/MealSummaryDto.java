package com.themealdbexplorer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for representing a summary of a meal in listings
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MealSummaryDto {
    private String id;
    private String name;
    private String thumbnail;
    private String category;
    private String area;
}
