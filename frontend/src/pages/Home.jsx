import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import SearchBar from '../components/SearchBar';
import MealList from '../components/MealList';

const HomePage = () => {
  const [meals, setMeals] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchPerformed, setSearchPerformed] = useState(false);

  const handleSearch = async (query) => {
    if (!query) return;
    
    setLoading(true);
    setError(null);
    try {
      setLoading(true);
      const data = await api.searchMeals(query);
      setMeals(Array.isArray(data) ? data : []);
      if (!data || data.length === 0) {
        setError('No recipes found. Try a different search term.');
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
      setSearchPerformed(true);
    }
  };

  // Load random meals and categories on initial render
  useEffect(() => {
    const fetchInitialData = async () => {
      setLoading(true);
      try {
        // Fetch random meals
        const mealsData = await api.searchMeals('a');
        setMeals((Array.isArray(mealsData) ? mealsData : []).slice(0, 6));

        // Fetch categories
        const categoriesData = await api.getCategories();
        setCategories(categoriesData);
      } catch (err) {
        console.error('Error fetching initial data:', err);
        setError('Failed to load data. Please refresh the page.');
      } finally {
        setLoading(false);
      }
    };

    fetchInitialData();
  }, []);

  return (
    <div className="home-page">
      {/* Hero Section */}
      <div className="bg-dark text-white py-5 mb-5">
        <div className="container py-5">
          <div className="row align-items-center">
            <div className="col-lg-6 mb-4 mb-lg-0">
              <h1 className="display-4 fw-bold mb-3">TheMealDB Explorer</h1>
              <p className="lead mb-4">
                Discover and explore thousands of delicious recipes from around the world. 
                Find your next favorite meal today!
              </p>
              <div className="d-flex flex-wrap gap-2">
                <Link to="/categories" className="btn btn-warning btn-lg px-4 me-2">
                  Browse Categories
                </Link>
              </div>
            </div>
            <div className="col-lg-6">
              <div className="position-relative">
                <div className="position-absolute top-0 start-0 w-100 h-100 bg-warning opacity-10 rounded" style={{ transform: 'rotate(3deg)' }}></div>
                <img 
                  src="https://www.themealdb.com/images/ingredients/Chicken.png" 
                  alt="Cooking ingredients"
                  className="img-fluid rounded shadow-lg"
                  style={{ position: 'relative', zIndex: 1 }}
                />
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Search Section */}
      <div className="container mb-5">
        <div className="row justify-content-center">
          <div className="col-lg-8">
            <div className="card shadow-sm border-0">
              <div className="card-body p-4">
                <h2 className="h4 mb-4 text-center">Find Your Perfect Recipe</h2>
                <SearchBar onSearch={handleSearch} loading={loading} />
                
                {/* Popular Categories */}
                <div className="mt-4">
                  <p className="text-muted mb-2 text-center">Popular categories:</p>
                  <div className="d-flex flex-wrap justify-content-center gap-2">
                    {categories.slice(0, 8).map(category => (
                      <Link 
                        key={category.strCategory} 
                        to={`/categories`}
                        className="btn btn-outline-primary btn-sm"
                        onClick={() => handleSearch(category.strCategory)}
                      >
                        {category.strCategory}
                      </Link>
                    ))}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Featured/Results Section */}
      <div className="container">
        {searchPerformed ? (
          <>
            <div className="d-flex justify-content-between align-items-center mb-4">
              <h2 className="h4 mb-0">Search Results</h2>
              <button 
                className="btn btn-outline-secondary btn-sm" 
                onClick={() => window.location.reload()}
              >
                Clear Search
              </button>
            </div>
            <MealList meals={meals} loading={loading} error={error} />
          </>
        ) : (
          <>
            <h2 className="h4 mb-4">Featured Recipes</h2>
            <MealList meals={meals} loading={loading} error={error} />
            
            {!loading && !error && (
              <div className="text-center mt-4">
                <Link to="/categories" className="btn btn-outline-primary">
                  Browse All Categories
                </Link>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
};

export default HomePage;
