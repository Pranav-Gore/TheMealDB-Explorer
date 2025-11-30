package com.themealdbexplorer.dto;

import lombok.Data;
import java.util.Map;

@Data
public class MealDTO {
    private String idMeal;
    private String strMeal;
    private String strCategory;
    private String strArea;
    private String strInstructions;
    private String strMealThumb;
    private String strYoutube;
    private Map<String, String> ingredients; // ingredient -> measurement
    private String strSource;
    private String strImageSource;
    private String strCreativeCommonsConfirmed;
    private String dateModified;
}
