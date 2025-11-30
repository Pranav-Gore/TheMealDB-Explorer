package com.themealdbexplorer.model.response;

import com.themealdbexplorer.model.Category;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class CategoryResponse extends BaseResponse {
    @JsonProperty("categories")
    private List<Category> categories;

    public List<Category> getCategories() {
        return categories;
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
    }
}
