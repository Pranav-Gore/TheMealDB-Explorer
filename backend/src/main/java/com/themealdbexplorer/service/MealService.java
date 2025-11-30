package com.themealdbexplorer.service;

import com.themealdbexplorer.dto.CategoryDTO;
import com.themealdbexplorer.dto.MealDetailDto;
import com.themealdbexplorer.dto.MealSummaryDto;
import com.themealdbexplorer.exception.ResourceNotFoundException;
import com.themealdbexplorer.model.Meal;
import com.themealdbexplorer.model.Category;
import com.themealdbexplorer.model.Ingredient;
import com.themealdbexplorer.model.response.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;
import java.util.stream.Collectors;

@Service
@CacheConfig(cacheNames = {"meals", "categories"})
public class MealService {

    private static final String API_BASE = "https://www.themealdb.com/api/json/v1/1";
    private static final String API_KEY = "1";
    private final RestTemplate restTemplate;

    @Autowired
    public MealService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Cacheable(value = "searchMeals", key = "#query", unless = "#result == null || #result.isEmpty()")
    public List<MealSummaryDto> searchMeals(String query) {
        String url = UriComponentsBuilder.fromHttpUrl(API_BASE + "/search.php")
                .queryParam("s", query)
                .queryParam("apiKey", API_KEY)
                .build().toUriString();

        MealListResponse response = restTemplate.getForObject(url, MealListResponse.class);
        if (response == null || response.getMeals() == null) {
            return Collections.emptyList();
        }
        return response.getMeals().stream()
                .map(this::convertToSummaryDto)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "randomMeal", key = "T(java.util.UUID).randomUUID().toString()", unless = "#result == null")
    public MealDetailDto getRandomMeal() {
        String url = UriComponentsBuilder.fromHttpUrl(API_BASE + "/random.php")
                .queryParam("apiKey", API_KEY)
                .build().toUriString();
                
        MealListResponse response = restTemplate.getForObject(url, MealListResponse.class);
        if (response == null || response.getMeals() == null || response.getMeals().isEmpty()) {
            throw new ResourceNotFoundException("No random meal found");
        }
        return convertToDetailDto(response.getMeals().get(0));
    }

    @Cacheable(value = "categories", unless = "#result == null || #result.isEmpty()")
    public List<CategoryDTO> getAllCategories() {
        String url = UriComponentsBuilder.fromHttpUrl(API_BASE + "/categories.php")
                .queryParam("apiKey", API_KEY)
                .build().toUriString();
                
        CategoryResponse response = restTemplate.getForObject(url, CategoryResponse.class);
        if (response == null || response.getCategories() == null) {
            return Collections.emptyList();
        }
        return response.getCategories().stream()
                .map(this::convertToCategoryDto)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "mealsByCategory", key = "#categoryName", unless = "#result == null || #result.isEmpty()")
    public List<MealSummaryDto> getMealsByCategory(String categoryName) {
        String url = UriComponentsBuilder.fromHttpUrl(API_BASE + "/filter.php")
                .queryParam("c", categoryName)
                .queryParam("apiKey", API_KEY)
                .build().toUriString();
                
        MealListResponse response = restTemplate.getForObject(url, MealListResponse.class);
        if (response == null || response.getMeals() == null) {
            throw new ResourceNotFoundException("Category", "name", categoryName);
        }
        return response.getMeals().stream()
                .map(this::convertToSummaryDto)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "mealById", key = "#id", unless = "#result == null")
    public MealDetailDto getMealDetails(String id) {
        String url = UriComponentsBuilder.fromHttpUrl(API_BASE + "/lookup.php")
                .queryParam("i", id)
                .queryParam("apiKey", API_KEY)
                .build().toUriString();
                
        MealListResponse response = restTemplate.getForObject(url, MealListResponse.class);
        if (response == null || response.getMeals() == null || response.getMeals().isEmpty()) {
            throw new ResourceNotFoundException("Meal", "id", id);
        }
        return convertToDetailDto(response.getMeals().get(0));
    }


    @Cacheable(value = "allAreas", unless = "#result == null || #result.isEmpty()")
    public List<String> getAreas() {
        String url = UriComponentsBuilder.fromHttpUrl(API_BASE + "/list.php")
                .queryParam("a", "list")
                .queryParam("apiKey", API_KEY)
                .build().toUriString();
                
        AreaListResponse response = restTemplate.getForObject(url, AreaListResponse.class);
        if (response == null || response.getMeals() == null) {
            return Collections.emptyList();
        }
        return response.getMeals().stream()
                .map(area -> area.getStrArea())
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "mealsByArea", key = "#area", unless = "#result == null || #result.isEmpty()")
    public List<Meal> getMealsByArea(String area) {
        String url = UriComponentsBuilder.fromHttpUrl(API_BASE + "/filter.php")
                .queryParam("a", area)
                .queryParam("apiKey", API_KEY)
                .build().toUriString();
                
        MealListResponse response = restTemplate.getForObject(url, MealListResponse.class);
        if (response == null || response.getMeals() == null) {
            throw new ResourceNotFoundException("Area", "name", area);
        }
        return response.getMeals();
    }

    @Cacheable(value = "ingredients", unless = "#result == null || #result.isEmpty()")
    public List<Ingredient> getAllIngredients() {
        String url = UriComponentsBuilder.fromHttpUrl(API_BASE + "/list.php")
                .queryParam("i", "list")
                .queryParam("apiKey", API_KEY)
                .build().toUriString();
                
        IngredientListResponse response = restTemplate.getForObject(url, IngredientListResponse.class);
        return response != null ? response.getMeals() : Collections.emptyList();
    }

    @Cacheable(value = "mealsByIngredient", key = "#ingredient", unless = "#result == null || #result.isEmpty()")
    public List<Meal> getMealsByIngredient(String ingredient) {
        String url = UriComponentsBuilder.fromHttpUrl(API_BASE + "/filter.php")
                .queryParam("i", ingredient)
                .queryParam("apiKey", API_KEY)
                .build().toUriString();
                
        MealListResponse response = restTemplate.getForObject(url, MealListResponse.class);
        if (response == null || response.getMeals() == null) {
            throw new ResourceNotFoundException("Ingredient", "name", ingredient);
        }
        return response.getMeals();
    }

    private MealSummaryDto convertToSummaryDto(Meal meal) {
        if (meal == null) return null;
        
        MealSummaryDto dto = new MealSummaryDto();
        dto.setId(meal.getIdMeal());
        dto.setName(meal.getStrMeal());
        dto.setCategory(meal.getStrCategory());
        dto.setArea(meal.getStrArea());
        dto.setThumbnail(meal.getStrMealThumb());
        return dto;
    }

    private MealDetailDto convertToDetailDto(Meal meal) {
        if (meal == null) return null;
        
        MealDetailDto dto = new MealDetailDto();
        dto.setId(meal.getIdMeal());
        dto.setName(meal.getStrMeal());
        dto.setCategory(meal.getStrCategory());
        dto.setArea(meal.getStrArea());
        dto.setInstructions(meal.getStrInstructions());
        dto.setThumbnail(meal.getStrMealThumb());
        dto.setYoutubeUrl(meal.getStrYoutube());
        
        // Map ingredients and measures
        List<MealDetailDto.Ingredient> ingredients = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            try {
                String ingredient = (String) meal.getClass()
                    .getMethod("getStrIngredient" + i)
                    .invoke(meal);
                String measure = (String) meal.getClass()
                    .getMethod("getStrMeasure" + i)
                    .invoke(meal);
                    
                if (ingredient != null && !ingredient.trim().isEmpty()) {
                    ingredients.add(new MealDetailDto.Ingredient(
                        ingredient.trim(),
                        measure != null ? measure.trim() : ""
                    ));
                }
            } catch (Exception e) {
                // Skip if method not found or invocation fails
            }
        }
        dto.setIngredients(ingredients);
        
        return dto;
    }
    
    private CategoryDTO convertToCategoryDto(Category category) {
        if (category == null) return null;
        
        CategoryDTO dto = new CategoryDTO();
        dto.setIdCategory(category.getIdCategory());
        dto.setStrCategory(category.getStrCategory());
        dto.setStrCategoryThumb(category.getStrCategoryThumb());
        dto.setStrCategoryDescription(category.getStrCategoryDescription());
        return dto;
    }

    @CacheEvict(allEntries = true, cacheNames = {"meals", "categories"})
    @Scheduled(fixedRateString = "${cache.ttl.meals}")
    public void clearCache() {
        // This method will be called by the scheduler to clear the cache
    }
}
