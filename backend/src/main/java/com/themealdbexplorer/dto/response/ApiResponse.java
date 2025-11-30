package com.themealdbexplorer.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * Base response wrapper for TheMealDB API responses
 * @param <T> Type of the data in the response
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiResponse<T> {
    private T meals;
}
