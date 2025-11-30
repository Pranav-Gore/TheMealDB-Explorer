import React from 'react';
import MealCard from './MealCard';

const MealList = ({ meals, loading, error }) => {
  if (loading) {
    return (
      <div className="text-center my-5">
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">Loading...</span>
        </div>
        <p className="mt-2">Searching for delicious recipes...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="alert alert-danger" role="alert">
        Error: {error}
      </div>
    );
  }

  if (!meals || meals.length === 0) {
    return (
      <div className="text-center my-5">
        <h4>No recipes found</h4>
        <p>Try searching for something else!</p>
      </div>
    );
  }

  // Ensure we have a valid array of meals with unique IDs
  const validMeals = Array.isArray(meals) 
    ? meals.filter(meal => meal && meal.idMeal)
    : [];

  // Create a Set to track unique meal IDs and filter out duplicates
  const uniqueMeals = [];
  const seenIds = new Set();
  
  validMeals.forEach(meal => {
    if (!seenIds.has(meal.idMeal)) {
      seenIds.add(meal.idMeal);
      uniqueMeals.push(meal);
    }
  });

  return (
    <div className="row">
      {uniqueMeals.map((meal, index) => (
        <MealCard 
          key={`${meal.idMeal || 'meal'}-${index}`}
          meal={meal} 
        />
      ))}
    </div>
  );
};

export default MealList;
