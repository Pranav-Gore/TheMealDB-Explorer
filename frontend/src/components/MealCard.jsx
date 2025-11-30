import React from 'react';
import { Link } from 'react-router-dom';

const MealCard = ({ meal }) => {
  return (
    <div className="col-md-4 mb-4">
      <div className="card h-100">
        <img 
          src={meal.strMealThumb || 'https://via.placeholder.com/300x200?text=No+Image'} 
          className="card-img-top" 
          alt={meal.strMeal}
          style={{ height: '200px', objectFit: 'cover' }}
        />
        <div className="card-body d-flex flex-column">
          <h5 className="card-title">{meal.strMeal}</h5>
          <div className="mb-2">
            <span className="badge bg-primary me-2">{meal.strCategory}</span>
            <span className="badge bg-secondary">{meal.strArea}</span>
          </div>
          <div className="mt-auto">
            <Link to={`/meal/${meal.idMeal}`} className="btn btn-outline-primary w-100">
              View Recipe
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export default MealCard;
