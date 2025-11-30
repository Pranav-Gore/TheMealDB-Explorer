import React from 'react';

const Footer = () => {
  return (
    <footer className="bg-dark text-white py-4 mt-5">
      <div className="container">
        <div className="row">
          <div className="col-12 text-center">
            <h5>TheMealDB Explorer</h5>
            <p className="mb-0">Discover and explore delicious recipes from around the world</p>
            <p className="mb-0 mt-2">
              <small>
                Powered by{' '}
                <a 
                  href="https://www.themealdb.com/" 
                  target="_blank" 
                  rel="noopener noreferrer"
                  className="text-warning text-decoration-none"
                >
                  TheMealDB API
                </a>
              </small>
            </p>
          </div>
        </div>
      </div>
    </footer>
  );
};

export default Footer;
