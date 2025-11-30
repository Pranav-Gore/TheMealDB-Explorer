const API_BASE_URL = 'http://localhost:8080/api';

export const api = {
  // Categories
  getCategories: async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/categories`);
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      return await response.json();
    } catch (error) {
      console.error('Error fetching categories:', error);
      throw error;
    }
  },

  // Meals by Category
  getMealsByCategory: async (category) => {
    const response = await fetch(`${API_BASE_URL}/meals/by-category/${encodeURIComponent(category)}`);
    return response.json();
  },

  // Meal Details
  getMealById: async (id) => {
    const response = await fetch(`${API_BASE_URL}/meals/${encodeURIComponent(id)}`);
    return response.json();
  },

  // Search Meals
  searchMeals: async (query) => {
    try {
      const response = await fetch(`${API_BASE_URL}/meals/search?q=${encodeURIComponent(query)}`);
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      return await response.json();
    } catch (error) {
      console.error('Error searching meals:', error);
      throw error;
    }
  },

  // Areas (Not implemented in backend yet)
  getAreas: async () => {
    return []; // TODO: Implement when backend supports areas
  },

  getMealsByArea: async (area) => {
    const response = await fetch(`${API_BASE_URL}/meals/by-area/${area}`);
    return response.json();
  },

  // Random Meal
  getRandomMeal: async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/meals/random`);
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      return await response.json();
    } catch (error) {
      console.error('Error fetching random meal:', error);
      throw error;
    }
  },

  // Ingredients (Not implemented in backend yet)
  getIngredients: async () => {
    return []; // TODO: Implement when backend supports ingredients
  },

  getMealsByIngredient: async (ingredient) => {
    const response = await fetch(`${API_BASE_URL}/meals/by-ingredient/${ingredient}`);
    return response.json();
  }
};

export default api;
