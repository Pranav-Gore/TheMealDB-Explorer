# TheMealDB Explorer

A modern, responsive web application for discovering and exploring delicious recipes from around the world, powered by TheMealDB API.

![TheMealDB Explorer Screenshot](screenshot.png)

## ✨ Features

- **Recipe Search** - Find recipes by name, ingredients, or cuisine
- **Category Browser** - Browse recipes by food categories
- **Random Meal** - Discover new recipes with the "I'm Feeling Hungry" feature
- **Recipe Details** - View comprehensive recipe information including:
  - Ingredients and measurements
  - Step-by-step instructions
  - Cooking area and category
  - YouTube video tutorial (when available)
  - Source link

## 🛠 Tech Stack

### Frontend
- React 18
- React Router v6
- Bootstrap 5
- React Icons
- Axios for API calls

### Backend
- Java 17
- Spring Boot 3.x
- Spring WebFlux (Reactive)
- Caffeine Cache
- Lombok
- MapStruct

## 🚀 Getting Started

### Prerequisites

- Java 17 or later
- Node.js 16+ and npm/yarn
- Maven

### Backend Setup

1. Navigate to the backend directory:
   ```bash
   cd backend
   ```

2. Build the project:
   ```bash
   mvn clean install
   ```

3. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The backend will start on `http://localhost:8080`

### Frontend Setup

1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   # or
   yarn install
   ```

3. Start the development server:
   ```bash
   npm run dev
   ```

The frontend will be available at `http://localhost:5173/`

## 🏗 Project Structure

```
FinfactorTheMealDB-Explorer/
├── backend/                    # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/themealdb/
│   │   │   │   ├── config/    # Configuration classes
│   │   │   │   ├── controller/# REST controllers
│   │   │   │   ├── dto/       # Data Transfer Objects
│   │   │   │   ├── exception/ # Exception handling
│   │   │   │   ├── model/     # Entity models
│   │   │   │   ├── repository/# Data access
│   │   │   │   ├── service/   # Business logic
│   │   │   │   └── ThemealdbApplication.java
│   │   │   └── resources/     # Application properties
│   │   └── test/              # Test files
│   └── pom.xml                # Maven configuration
│
├── frontend/                   # React frontend
│   ├── public/                # Static files
│   └── src/
│       ├── components/        # Reusable components
│       ├── pages/             # Page components
│       ├── services/          # API services
│       ├── styles/            # Global styles
│       ├── App.jsx            # Main App component
│       └── index.js           # Entry point
│
└── README.md                  # This file
```

## 🔄 Caching Strategy

The backend implements caching to improve performance and reduce API calls to TheMealDB:

- **Cache Provider**: Caffeine
- **Default TTL**: 1 hour for all cached items
- **Maximum Size**: 1000 entries per cache
- **Cached Endpoints**:
  - `/api/categories`
  - `/api/meals/{id}`
  - `/api/meals/by-category/{category}`
  - `/api/meals/random`
  - `/api/areas`

## 🌐 API Endpoints

| Method | Endpoint                     | Description                          |
|--------|-------------------------------|--------------------------------------|
| GET    | /api/meals/search?q={query}   | Search for meals by name             |
| GET    | /api/meals/{id}              | Get meal details by ID               |
| GET    | /api/meals/random            | Get a random meal                    |
| GET    | /api/categories              | Get all meal categories              |
| GET    | /api/meals/by-category/{name}| Get meals by category                |
| GET    | /api/areas                   | Get all meal areas/cuisines          |
| GET    | /api/meals/by-area/{area}    | Get meals by area/cuisine            |

## 🧪 Testing

### Backend Tests
Run all backend tests:
```bash
cd backend
mvn test
```

### Frontend Tests
Run frontend tests:
```bash
cd frontend
npm test
```

## 🚀 Deployment

### Backend
Package as a JAR:
```bash
cd backend
mvn clean package
java -jar target/themealdb-0.0.1-SNAPSHOT.jar
```

### Frontend
Create a production build:
```bash
cd frontend
npm run build
```

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- [TheMealDB](https://www.themealdb.com/) for the amazing free API
- [Bootstrap](https://getbootstrap.com/) for the responsive design
- [React Icons](https://react-icons.github.io/react-icons/) for the beautiful icons
