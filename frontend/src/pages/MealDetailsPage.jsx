import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import api from '../services/api';

// Error Boundary Component
class ErrorBoundary extends React.Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false, error: null };
  }

  static getDerivedStateFromError(error) {
    return { hasError: true, error };
  }

  componentDidCatch(error, errorInfo) {
    console.error('Error in component:', error, errorInfo);
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className="container my-5">
          <div className="alert alert-danger">
            <h4>Something went wrong</h4>
            <p>{this.state.error?.message || 'An unexpected error occurred'}</p>
            <button 
              className="btn btn-primary" 
              onClick={() => window.location.reload()}
            >
              Reload Page
            </button>
          </div>
        </div>
      );
    }

    return this.props.children;
  }
}

const MealDetailsPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [meal, setMeal] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchMealDetails = async () => {
      try {
        setLoading(true);
        setError(null);
        const data = await api.getMealById(id);
        console.log('Meal data received:', data); // Debug log
        
        // Handle both response formats: direct object or {meals: [...]}
        if (data && (data.id || (data.meals && data.meals.length > 0))) {
          setMeal(data.id ? data : data.meals[0]);
        } else {
          setError('Meal not found');
        }
      } catch (err) {
        console.error('Error fetching meal details:', err);
        setError(`Failed to load meal details: ${err.message || 'Unknown error'}`);
      } finally {
        setLoading(false);
      }
    };

    fetchMealDetails();
  }, [id]);

  // Safely extract ingredients and measures from meal object
  const getIngredients = () => {
    if (!meal) return [];
    
    const ingredients = [];
    for (let i = 1; i <= 20; i++) {
      const ingredient = meal[`strIngredient${i}`] || meal[`ingredient${i}`] || '';
      const measure = meal[`strMeasure${i}`] || meal[`measure${i}`] || '';
      
      if (ingredient && typeof ingredient === 'string' && ingredient.trim() !== '') {
        ingredients.push({
          name: ingredient.trim(),
          measure: measure && typeof measure === 'string' ? measure.trim() : 'to taste'
        });
      }
    }
    return ingredients;
  };

  // Safely format instructions
  const formatInstructions = (instructions) => {
    if (!instructions) return [];
    return instructions
      .split('\r\n')
      .filter(step => step.trim() !== '');
  };

  const instructions = meal?.instructions 
    ? formatInstructions(meal.instructions)
    : [];

  const ingredients = getIngredients();

  if (loading) {
    return (
      <div className="container my-5 text-center">
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">Loading...</span>
        </div>
        <p className="mt-2">Loading recipe details...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="container my-5">
        <div className="alert alert-danger">
          <h4 className="alert-heading">Error</h4>
          <p>{error}</p>
          <button className="btn btn-primary" onClick={() => navigate('/')}>
            Back to Home
          </button>
        </div>
      </div>
    );
  }

  if (!meal) {
    return (
      <div className="container my-5">
        <div className="alert alert-warning">
          <h4>Meal not found</h4>
          <p>The requested meal could not be found.</p>
          <Link to="/" className="btn btn-primary">
            Back to Home
          </Link>
        </div>
      </div>
    );
  }

  // Safely extract YouTube video ID from URL
  const getYoutubeId = (url) => {
    if (!url || typeof url !== 'string') return null;
    try {
      const regExp = /^.*(youtu.be\/|v\/|u\/\w\/|embed\/|watch\?v=|&v=)([^#&?]*).*/;
      const match = url.match(regExp);
      return (match && match[2]?.length === 11) ? match[2] : null;
    } catch (error) {
      console.error('Error parsing YouTube URL:', error);
      return null;
    }
  };

  // Safely get meal properties with defaults
  const mealName = meal.strMeal || meal.name || 'Unnamed Meal';
  const mealThumb = meal.strMealThumb || meal.thumbnail || '';
  const mealCategory = meal.strCategory || meal.category || 'Unknown';
  const mealArea = meal.strArea || meal.area || 'Unknown';
  const youtubeId = getYoutubeId(meal.strYoutube || meal.youtubeUrl || '');

  return (
    <ErrorBoundary>
      <div className="container my-4">
      <button 
        onClick={() => navigate(-1)} 
        className="btn btn-outline-secondary mb-4"
      >
        &larr; Back to results
      </button>

      <div className="row">
        <div className="col-md-6">
          <img 
            src={meal.strMealThumb} 
            alt={meal.strMeal} 
            className="img-fluid rounded shadow"
          />
          
          <div className="mt-4">
            <h2>{meal.strMeal}</h2>
            <div className="d-flex gap-2 mb-3">
              <span className="badge bg-primary">{meal.strCategory}</span>
              <span className="badge bg-secondary">{meal.strArea}</span>
              {meal.strTags && meal.strTags.split(',').map(tag => (
                <span key={tag} className="badge bg-info text-dark">{tag.trim()}</span>
              ))}
            </div>

            {youtubeId && (
              <div className="mt-4">
                <h4>Video Recipe</h4>
                <div className="ratio ratio-16x9">
                  <iframe 
                    src={`https://www.youtube.com/embed/${youtubeId}`}
                    title={meal.strMeal}
                    allowFullScreen
                  ></iframe>
                </div>
              </div>
            )}
          </div>
        </div>

        <div className="col-md-6">
          <div className="card h-100">
            <div className="card-body">
              <h4 className="card-title mb-4">Ingredients</h4>
              <ul className="list-group list-group-flush mb-4">
                {ingredients.map((ingredient, index) => (
                  <li key={index} className="list-group-item d-flex justify-content-between align-items-center">
                    <span>{ingredient.name}</span>
                    <span className="text-muted">{ingredient.measure}</span>
                  </li>
                ))}
              </ul>

              <h4 className="mb-3">Instructions</h4>
              <div className="instructions">
                {instructions.length > 0 ? (
                  instructions.map((paragraph, index) => (
                    <p key={index} className="mb-3">{paragraph}</p>
                  ))
                ) : (
                  <p className="text-muted">No instructions available for this recipe.</p>
                )}
              </div>

              {meal.strSource && (
                <div className="mt-4">
                  <a 
                    href={meal.strSource} 
                    target="_blank" 
                    rel="noopener noreferrer"
                    className="btn btn-outline-primary"
                  >
                    View Original Source
                  </a>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
      </div>
    </ErrorBoundary>
  );
};

export default MealDetailsPage;
