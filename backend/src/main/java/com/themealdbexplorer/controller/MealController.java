package com.themealdbexplorer.controller;

import com.themealdbexplorer.dto.CategoryDTO;
import com.themealdbexplorer.dto.MealDetailDto;
import com.themealdbexplorer.dto.MealSummaryDto;
import com.themealdbexplorer.service.MealService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api")
@Tag(name = "Meal API", description = "API for exploring meals from TheMealDB")
public class MealController {

    private final MealService mealService;

    public MealController(MealService mealService) {
        this.mealService = mealService;
    }

    @Operation(summary = "Search meals by name",
              description = "Search for meals containing the given query in their name")
    @ApiResponse(responseCode = "200", description = "Successfully found meals",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = MealSummaryDto.class))))
    @GetMapping(value = "/meals/search", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<MealSummaryDto>> searchMeals(
            @Parameter(description = "Search query for meal names", required = true)
            @RequestParam @NotBlank(message = "Search query cannot be empty") String q) {
        return ResponseEntity.ok(mealService.searchMeals(q));
    }

    @Operation(summary = "Get meal details by ID",
              description = "Retrieve detailed information about a specific meal")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved meal details",
                content = @Content(schema = @Schema(implementation = MealDetailDto.class)))
    @ApiResponse(responseCode = "404", description = "Meal not found")
    @GetMapping(value = "/meals/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MealDetailDto> getMealDetails(
            @Parameter(description = "ID of the meal to retrieve", required = true)
            @PathVariable @NotBlank(message = "Meal ID cannot be empty") String id) {
        MealDetailDto meal = mealService.getMealDetails(id);
        return meal != null ? 
               ResponseEntity.ok(meal) : 
               ResponseEntity.notFound().build();
    }

    @Operation(summary = "Get all meal categories",
              description = "Retrieve a list of all available meal categories")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved categories",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = CategoryDTO.class))))
    @GetMapping(value = "/categories", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CategoryDTO>> getAllCategories() {
        return ResponseEntity.ok(mealService.getAllCategories());
    }

    @Operation(summary = "Get meals by category",
              description = "Retrieve all meals belonging to a specific category")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved meals by category",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = MealSummaryDto.class))))
    @GetMapping(value = "/meals/by-category/{categoryName}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<MealSummaryDto>> getMealsByCategory(
            @Parameter(description = "Name of the category", required = true)
            @PathVariable @NotBlank(message = "Category name cannot be empty") String categoryName) {
        return ResponseEntity.ok(mealService.getMealsByCategory(categoryName));
    }

    @Operation(summary = "Get a random meal",
              description = "Retrieve a randomly selected meal with full details")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved a random meal",
                content = @Content(schema = @Schema(implementation = MealDetailDto.class)))
    @GetMapping(value = "/meals/random", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MealDetailDto> getRandomMeal() {
        return ResponseEntity.ok(mealService.getRandomMeal());
    }
}