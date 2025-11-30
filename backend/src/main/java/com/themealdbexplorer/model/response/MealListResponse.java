package com.themealdbexplorer.model.response;

import com.themealdbexplorer.model.Meal;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class MealListResponse {
    @JsonProperty("meals")
    private List<Meal> meals;

    public List<Meal> getMeals() {
        return meals;
    }

    public void setMeals(List<Meal> meals) {
        this.meals = meals;
    }
}
