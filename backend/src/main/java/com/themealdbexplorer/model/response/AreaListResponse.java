package com.themealdbexplorer.model.response;

import com.themealdbexplorer.model.Area;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class AreaListResponse extends BaseResponse {
    @JsonProperty("meals")
    private List<Area> meals;

    public List<Area> getMeals() {
        return meals;
    }

    public void setMeals(List<Area> meals) {
        this.meals = meals;
    }
}
