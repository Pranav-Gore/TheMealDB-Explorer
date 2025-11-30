import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import MealList from '../components/MealList';

const CategoriesPage = () => {
  const [categories, setCategories] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState(null);
  const [meals, setMeals] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [categoryLoading, setCategoryLoading] = useState(false);

  // Fetch all categories on component mount and filter out 'Beef'
  useEffect(() => {
    const fetchCategories = async () => {
      try {
        setLoading(true);
        const data = await api.getCategories();
        // Filter out 'Beef' category
        const filteredCategories = data.filter(category => 
          category.strCategory.toLowerCase() !== 'beef'
        );
        setCategories(filteredCategories);
        setLoading(false);
      } catch (err) {
        setError(err.message);
        setLoading(false);
      }
    };

    fetchCategories();
  }, []);

  // Handle category selection
  const handleCategoryClick = async (category) => {
    console.log('Category clicked:', category);
    setSelectedCategory(category);
    setCategoryLoading(true);
    setError(null);
    
    try {
      console.log('Fetching meals for category:', category);
      const data = await api.getMealsByCategory(category);
      console.log('Received data:', data);
      
      if (!data) {
        throw new Error('No data received from API');
      }
      
      const mealsArray = Array.isArray(data) 
        ? data.map(meal => ({
            idMeal: meal.id,
            strMeal: meal.name,
            strMealThumb: meal.thumbnail,
            strCategory: meal.category,
            strArea: meal.area
          })) 
        : [];
      console.log('Processed meals array:', mealsArray);
      setMeals(mealsArray);
      
    } catch (err) {
      console.error('Error in handleCategoryClick:', {
        error: err,
        message: err.message,
        stack: err.stack
      });
      setError(`Failed to load meals for ${category}. ${err.message || 'Please try again.'}`);
      setMeals([]);
    } finally {
      setCategoryLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="container my-5 text-center">
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">Loading...</span>
        </div>
        <p className="mt-2">Loading categories...</p>
      </div>
    );
  }

  if (error && !selectedCategory) {
    return (
      <div className="container my-5">
        <div className="alert alert-danger">
          <h4>Error</h4>
          <p>{error}</p>
          <Link to="/" className="btn btn-primary">
            Back to Home
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="container my-4">
      <h1 className="mb-4">Categories</h1>
      
      <div className="row">
        {/* Categories List */}
        <div className="col-md-3">
          <div className="list-group">
            {categories.map((category) => (
              <button
                key={category.strCategory}
                className={`list-group-item list-group-item-action d-flex justify-content-between align-items-center ${
                  selectedCategory === category.strCategory ? 'active' : ''
                }`}
                onClick={() => handleCategoryClick(category.strCategory)}
                disabled={categoryLoading}
              >
                {category.strCategory}
                <span className="badge bg-primary rounded-pill">
                  {categoryLoading && selectedCategory === category.strCategory ? (
                    <span className="spinner-border spinner-border-sm" role="status"></span>
                  ) : null}
                </span>
              </button>
            ))}
          </div>
        </div>

        {/* Meals Grid */}
        <div className="col-md-9">
          {selectedCategory && (
            <div>
              <h2 className="mb-4">{selectedCategory} Recipes</h2>
              {categoryLoading ? (
                <div className="text-center my-5">
                  <div className="spinner-border text-primary" role="status">
                    <span className="visually-hidden">Loading...</span>
                  </div>
                  <p className="mt-2">Loading {selectedCategory} recipes...</p>
                </div>
              ) : error ? (
                <div className="alert alert-danger">
                  <p>{error}</p>
                  <button 
                    className="btn btn-outline-secondary" 
                    onClick={() => handleCategoryClick(selectedCategory)}
                  >
                    Retry
                  </button>
                </div>
              ) : (
                <MealList 
                  meals={meals} 
                  loading={categoryLoading} 
                  error={error} 
                />
              )}
            </div>
          )}
          {!selectedCategory && (
            <div className="text-center text-muted my-5">
              <h4>Select a category to view recipes</h4>
              <p className="lead">Click on any category from the list to see available recipes.</p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default CategoriesPage;