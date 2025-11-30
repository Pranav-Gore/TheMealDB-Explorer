package com.themealdbexplorer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for detailed meal information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MealDetailDto {
    private String id;
    private String name;
    private String category;
    private String area;
    private String instructions;
    private String thumbnail;
    private String youtubeUrl;
    private List<Ingredient> ingredients;
    
    /**
     * Inner class representing an ingredient with its measure
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Ingredient {
        private String name;
        private String measure;
    }
}
