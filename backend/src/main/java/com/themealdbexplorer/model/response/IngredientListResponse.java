package com.themealdbexplorer.model.response;

import com.themealdbexplorer.model.Ingredient;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class IngredientListResponse extends BaseResponse {
    @JsonProperty("meals")
    private List<Ingredient> meals;

    public List<Ingredient> getMeals() {
        return meals;
    }

    public void setMeals(List<Ingredient> meals) {
        this.meals = meals;
    }
}
