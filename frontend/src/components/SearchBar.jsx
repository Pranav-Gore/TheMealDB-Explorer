import React, { useState, useEffect, useRef } from 'react';

const SearchBar = ({ onSearch, loading, initialValue = '' }) => {
  const [searchTerm, setSearchTerm] = useState(initialValue);
  const [isFocused, setIsFocused] = useState(false);
  const inputRef = useRef(null);

  // Auto-focus search input on component mount
  useEffect(() => {
    if (inputRef.current) {
      inputRef.current.focus();
    }
  }, []);

  const handleSubmit = (e) => {
    e.preventDefault();
    if (searchTerm.trim()) {
      onSearch(searchTerm.trim());
    }
  };

  // Handle keyboard shortcut (Ctrl+K or Cmd+K) to focus search
  useEffect(() => {
    const handleKeyDown = (e) => {
      if ((e.ctrlKey || e.metaKey) && e.key === 'k') {
        e.preventDefault();
        inputRef.current?.focus();
      } else if (e.key === 'Escape') {
        inputRef.current?.blur();
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, []);

  return (
    <div className="search-bar mb-5">
      <div className="row justify-content-center">
        <div className="col-lg-8 col-xl-6">
          <form onSubmit={handleSubmit}>
            <div className={`input-group input-group-lg shadow-sm ${isFocused ? 'focus-ring' : ''}`}>
              <span className="input-group-text bg-white border-end-0">
                <i className={`bi bi-search ${isFocused ? 'text-primary' : 'text-muted'}`}></i>
              </span>
              <input
                ref={inputRef}
                type="text"
                className="form-control border-start-0 ps-0"
                placeholder="Search for recipes, ingredients, or cuisines..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                onFocus={() => setIsFocused(true)}
                onBlur={() => setIsFocused(false)}
                aria-label="Search recipes"
                disabled={loading}
                style={{
                  boxShadow: 'none',
                  borderColor: isFocused ? '#86b7fe' : '#ced4da',
                  transition: 'border-color 0.15s ease-in-out, box-shadow 0.15s ease-in-out',
                }}
              />
              <button 
                className={`btn ${searchTerm.trim() ? 'btn-primary' : 'btn-outline-secondary'}`} 
                type="submit"
                disabled={loading || !searchTerm.trim()}
                style={{
                  minWidth: '120px',
                  transition: 'all 0.2s ease-in-out',
                }}
              >
                {loading ? (
                  <>
                    <span 
                      className="spinner-border spinner-border-sm me-2" 
                      role="status" 
                      aria-hidden="true"
                    ></span>
                    Searching...
                  </>
                ) : (
                  <>
                    <i className="bi bi-search me-2"></i>
                    {window.innerWidth >= 768 ? 'Search' : 'Go'}
                  </>
                )}
              </button>
            </div>
            <div className="d-flex justify-content-between align-items-center mt-2">
              <div className="text-muted small">
                <kbd className="bg-light text-dark d-none d-md-inline">
                  {navigator.platform.includes('Mac') ? '⌘' : 'Ctrl'}+K
                </kbd> to focus
              </div>
              <div className="text-muted small">
                <small>Try: pasta, chicken, dessert, etc.</small>
              </div>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default SearchBar;
