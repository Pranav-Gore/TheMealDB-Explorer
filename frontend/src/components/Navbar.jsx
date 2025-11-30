import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../services/api';

const Navbar = () => {
  const navigate = useNavigate();
  const [isLoading, setIsLoading] = useState(false);

  const handleRandomMeal = async () => {
    try {
      setIsLoading(true);
      const data = await api.getRandomMeal();
      if (data?.meals?.[0]?.idMeal) {
        navigate(`/meal/${data.meals[0].idMeal}`);
      }
    } catch (error) {
      console.error('Error fetching random meal:', error);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
      <div className="container">
        <Link className="navbar-brand" to="/">TheMealDB Explorer</Link>
        <button 
          className="navbar-toggler" 
          type="button" 
          data-bs-toggle="collapse" 
          data-bs-target="#navbarNav"
          aria-controls="navbarNav"
          aria-expanded="false"
          aria-label="Toggle navigation"
        >
          <span className="navbar-toggler-icon"></span>
        </button>
        <div className="collapse navbar-collapse" id="navbarNav">
          <ul className="navbar-nav me-auto">
            <li className="nav-item">
              <Link className="nav-link" to="/">Home</Link>
            </li>
            <li className="nav-item">
              <Link className="nav-link" to="/categories">Categories</Link>
            </li>
            <li className="nav-item">
              <Link className="nav-link" to="/areas">Areas</Link>
            </li>
          </ul>
          <div className="d-flex">
            <button 
              className={`btn ${isLoading ? 'btn-warning' : 'btn-outline-warning'} me-2`} 
              onClick={handleRandomMeal}
              disabled={isLoading}
            >
              {isLoading ? (
                <>
                  <span className="spinner-border spinner-border-sm me-1" role="status" aria-hidden="true"></span>
                  Finding...
                </>
              ) : (
                <>
                  <i className="bi bi-egg-fried me-1"></i> I'm Feeling Hungry
                </>
              )}
            </button>
            <form className="d-flex" role="search">
              <input 
                className="form-control me-2" 
                type="search" 
                placeholder="Search recipes..." 
                aria-label="Search"
              />
              <button className="btn btn-outline-light" type="submit">
                <i className="bi bi-search"></i>
              </button>
            </form>
          </div>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;