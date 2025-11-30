package com.themealdbexplorer.client;

import com.themealdbexplorer.dto.CategoryDTO;
import com.themealdbexplorer.dto.MealDetailDto;
import com.themealdbexplorer.dto.MealSummaryDto;
import com.themealdbexplorer.exception.ExternalServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import com.themealdbexplorer.config.MealDbConfig;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Client for interacting with TheMealDB API
 */
@Component
public class TheMealDbClient {
    private static final Logger logger = LoggerFactory.getLogger(TheMealDbClient.class);
    private static final String API_KEY_PARAM = "apiKey";
    
    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String apiKey;
    
    // Cache for storing API responses
    private final Map<String, Object> responseCache = new HashMap<>();
    private final Set<String> cacheMisses = new HashSet<>();

    public TheMealDbClient(RestTemplate restTemplate, MealDbConfig mealDbConfig) {
        this.restTemplate = restTemplate;
        this.baseUrl = mealDbConfig.getBaseUrl();
        this.apiKey = mealDbConfig.getApiKey();
        logger.info("Initialized TheMealDbClient with base URL: {}", baseUrl);
    }

    /**
     * Search for meals by name
     * @param name Name of the meal to search for
     * @return List of matching meals
     */
    public List<MealSummaryDto> searchMealsByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            logger.warn("Attempted to search with empty meal name");
            return Collections.emptyList();
        }

        String cacheKey = "search:" + name.trim().toLowerCase();
        if (responseCache.containsKey(cacheKey)) {
            logger.debug("Cache hit for search: {}", name);
            return (List<MealSummaryDto>) responseCache.get(cacheKey);
        }
        
        logger.debug("Cache miss for search: {}", name);
        cacheMisses.add(cacheKey);

        String url = buildUrl("/search.php", Collections.singletonMap("s", name.trim()));
        logger.debug("Searching meals by name: '{}' at URL: {}", name, url);
        
        try {
            List<MealSummaryDto> result = executeMealListRequest(url);
            responseCache.put(cacheKey, result);
            return result;
        } catch (Exception e) {
            handleExternalServiceError("searchMealsByName", url, e);
            return Collections.emptyList();
        }
    }

    /**
     * Get meal details by ID
     * @param id The ID of the meal to retrieve
     * @return Meal details or null if not found
     */
    public MealDetailDto getMealById(String id) {
        if (id == null || id.trim().isEmpty()) {
            logger.warn("Attempted to get meal with empty ID");
            return null;
        }

        String cacheKey = "meal:" + id.trim();
        if (responseCache.containsKey(cacheKey)) {
            logger.debug("Cache hit for meal ID: {}", id);
            return (MealDetailDto) responseCache.get(cacheKey);
        }
        
        logger.debug("Cache miss for meal ID: {}", id);
        cacheMisses.add(cacheKey);

        String url = buildUrl("/lookup.php", Collections.singletonMap("i", id.trim()));
        logger.debug("Fetching meal by ID: {} at URL: {}", id, url);
        
        try {
            List<MealDetailDto> meals = executeMealDetailListRequest(url);
            if (meals.isEmpty()) {
                logger.info("No meal found with ID: {}", id);
                return null;
            }
            MealDetailDto meal = meals.get(0);
            responseCache.put(cacheKey, meal);
            return meal;
        } catch (Exception e) {
            handleExternalServiceError("getMealById", url, e);
            return null;
        }
    }

    /**
     * Get all meal categories
     * @return List of all available categories
     */
    public List<CategoryDTO> getCategories() {
        String cacheKey = "categories";
        if (responseCache.containsKey(cacheKey)) {
            logger.debug("Cache hit for categories");
            return (List<CategoryDTO>) responseCache.get(cacheKey);
        }
        
        logger.debug("Cache miss for categories");
        cacheMisses.add(cacheKey);

        String url = buildUrl("/categories.php", Collections.emptyMap());
        logger.debug("Fetching all meal categories from URL: {}", url);
        
        try {
            ResponseEntity<Map<String, List<CategoryDTO>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Map<String, List<CategoryDTO>>>() {}
            );
            
            if (response.getBody() == null || !response.getBody().containsKey("categories")) {
                logger.warn("Unexpected response format when fetching categories");
                return Collections.emptyList();
            }
            
            List<CategoryDTO> categories = response.getBody().get("categories");
            logger.debug("Retrieved {} categories", categories.size());
            responseCache.put(cacheKey, categories);
            return categories;
        } catch (Exception e) {
            handleExternalServiceError("getCategories", url, e);
            return Collections.emptyList();
        }
    }

    /**
     * Get meals by category
     * @param category Category name
     * @return List of meals in the specified category
     */
    public List<MealSummaryDto> getMealsByCategory(String category) {
        String url = buildUrl("/filter.php", Collections.singletonMap("c", category));
        return executeMealListRequest(url);
    }

    /**
     * Get a random meal
     * @return A random meal
     */
    public MealDetailDto getRandomMeal() {
        String url = buildUrl("/random.php", Collections.emptyMap());
        
        List<MealDetailDto> meals = executeMealDetailListRequest(url);
        return meals.isEmpty() ? null : meals.get(0);
    }

    private String buildUrl(String endpoint, Map<String, String> params) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl + endpoint)
                .queryParam(API_KEY_PARAM, apiKey);
        
        params.forEach(builder::queryParam);
        String url = builder.build().toUriString();
        logger.trace("Built URL: {}", url);
        
        return url;
    }

    private List<MealSummaryDto> executeMealListRequest(String url) {
        try {
            logger.debug("Executing meal list request to: {}", url);
            long startTime = System.currentTimeMillis();
            
            ResponseEntity<Map<String, List<Map<String, String>>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Map<String, List<Map<String, String>>>>() {}
            );
            
            long duration = System.currentTimeMillis() - startTime;
            logger.debug("Meal list request completed in {} ms", duration);
            
            if (response.getBody() == null || !response.getBody().containsKey("meals")) {
                logger.debug("No meals found in response");
                return Collections.emptyList();
            }
            
            List<Map<String, String>> mealsData = response.getBody().get("meals");
            if (mealsData == null) {
                return Collections.emptyList();
            }
            
            List<MealSummaryDto> result = mealsData.stream()
                    .map(mealData -> mapToMealSummaryDto(mealData))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
                    
            logger.debug("Retrieved {} meals", result.size());
            return result;
        } catch (HttpClientErrorException.NotFound e) {
            logger.debug("No meals found (404) for URL: {}", url);
            return Collections.emptyList();
        }
    }

    private MealSummaryDto mapToMealSummaryDto(Map<String, String> mealData) {
        if (mealData == null) {
            return null;
        }
        
        MealSummaryDto dto = new MealSummaryDto();
        dto.setId(mealData.get("idMeal"));
        dto.setName(mealData.get("strMeal"));
        dto.setCategory(mealData.get("strCategory"));
        dto.setArea(mealData.get("strArea"));
        dto.setThumbnail(mealData.get("strMealThumb"));
        return dto;
    }

    private List<MealDetailDto> executeMealDetailListRequest(String url) {
        try {
            logger.debug("Executing meal detail request to: {}", url);
            long startTime = System.currentTimeMillis();
            
            ResponseEntity<Map<String, List<Map<String, String>>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Map<String, List<Map<String, String>>>>() {}
            );
            
            long duration = System.currentTimeMillis() - startTime;
            logger.debug("Meal detail request completed in {} ms", duration);
            
            if (response.getBody() == null || !response.getBody().containsKey("meals")) {
                logger.debug("No meal details found in response");
                return Collections.emptyList();
            }
            
            List<Map<String, String>> mealsData = response.getBody().get("meals");
            if (mealsData == null) {
                return Collections.emptyList();
            }
            
            List<MealDetailDto> result = mealsData.stream()
                    .map(this::mapToMealDetailDto)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
                    
            logger.debug("Retrieved {} meal details", result.size());
            return result;
        } catch (HttpClientErrorException.NotFound e) {
            logger.debug("No meal details found (404) for URL: {}", url);
            return Collections.emptyList();
        }
    }
    
    private void handleExternalServiceError(String operation, String url, Exception e) {
        String errorMsg = String.format("Error in %s: %s", operation, e.getMessage());
        
        if (e instanceof HttpClientErrorException) {
            HttpClientErrorException httpEx = (HttpClientErrorException) e;
            logger.error("HTTP Client Error ({}): {} - URL: {}", 
                httpEx.getStatusCode(), errorMsg, url, e);
            throw new ExternalServiceException("External service returned an error: " + 
                httpEx.getStatusText(), httpEx);
        } else if (e instanceof HttpServerErrorException) {
            HttpServerErrorException httpEx = (HttpServerErrorException) e;
            logger.error("HTTP Server Error ({}): {} - URL: {}", 
                httpEx.getStatusCode(), errorMsg, url, e);
            throw new ExternalServiceException("External service is currently unavailable", httpEx);
        } else if (e instanceof ResourceAccessException) {
            logger.error("Network error in {}: {} - URL: {}", operation, errorMsg, url, e);
            throw new ExternalServiceException("Unable to connect to the external service", e);
        } else {
            logger.error("Unexpected error in {}: {} - URL: {}", operation, errorMsg, url, e);
            logger.error(errorMsg, e);
            throw new ExternalServiceException("Failed to communicate with TheMealDB service: " + e.getMessage(), e);
        }
    }

    private MealDetailDto mapToMealDetailDto(Map<String, String> mealData) {
        MealDetailDto dto = new MealDetailDto();
        dto.setId(mealData.get("idMeal"));
        dto.setName(mealData.get("strMeal"));
        dto.setCategory(mealData.get("strCategory"));
        dto.setArea(mealData.get("strArea"));
        dto.setInstructions(mealData.get("strInstructions"));
        dto.setThumbnail(mealData.get("strMealThumb"));
        dto.setYoutubeUrl(mealData.get("strYoutube"));
        
        // Extract ingredients and measures
        List<MealDetailDto.Ingredient> ingredients = extractIngredients(mealData);
        dto.setIngredients(ingredients);
        
        return dto;
    }

    private List<MealDetailDto.Ingredient> extractIngredients(Map<String, String> mealData) {
        List<MealDetailDto.Ingredient> ingredients = new java.util.ArrayList<>();
        
        // TheMealDB API provides up to 20 ingredients (strIngredient1-20)
        for (int i = 1; i <= 20; i++) {
            String ingredient = mealData.get("strIngredient" + i);
            String measure = mealData.get("strMeasure" + i);
            
            if (ingredient != null && !ingredient.trim().isEmpty()) {
                ingredients.add(new MealDetailDto.Ingredient(ingredient, measure));
            }
        }
        
        return ingredients;
    }
}
