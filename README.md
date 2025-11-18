# भारतीय साहित्य संग्रह (Indian Literature Collection)

A full-stack web application for managing Indian literature inventory with a Spring Boot REST API backend and React frontend. This application celebrates the rich heritage of Indian literature from classical works to contemporary masterpieces.

## Features

### Backend Features
- **CRUD Operations**: Create, Read, Update, Delete books
- **Search Functionality**: Search by title, author, genre, publisher, ISBN
- **Stock Management**: Track quantity, add/remove stock, low stock alerts
- **Advanced Queries**: Find books in/out of stock, filter by publication year
- **Data Validation**: Input validation with proper error handling
- **H2 Database**: In-memory database with sample Indian literature data

### Frontend Features
- **Indian-themed UI**: Beautiful design inspired by Indian cultural elements
- **Dashboard**: Overview with statistics and featured books
- **Book Management**: Add, edit, delete books with intuitive forms
- **Advanced Search**: Real-time search with multiple filters
- **Stock Management**: Easy stock updates with modal interface
- **Mobile Responsive**: Works seamlessly on all devices

## Featured Indian Authors & Books

The system comes pre-loaded with a curated collection of Indian literature including:

### Classical Literature
- **Rabindranath Tagore** - Gitanjali (Nobel Prize winner)
- **R.K. Narayan** - The Guide, Malgudi Days
- **Khushwant Singh** - Train to Pakistan

### Contemporary Fiction
- **Salman Rushdie** - Midnight's Children
- **Arundhati Roy** - The God of Small Things
- **Vikram Seth** - A Suitable Boy
- **Aravind Adiga** - The White Tiger
- **Jhumpa Lahiri** - Interpreter of Maladies

### Non-Fiction & Autobiography
- **A.P.J. Abdul Kalam** - Wings of Fire
- **Kiran Desai** - The Inheritance of Loss

## Technology Stack

### Backend
- **Java 17**
- **Spring Boot 3.1.5**
- **Spring Data JPA**
- **H2 Database**
- **Maven**
- **Bean Validation**

### Frontend
- **React 18**
- **Axios** for API calls
- **Font Awesome** for icons
- **Modern CSS** with Indian-inspired styling
- **React Router** for navigation

## Project Structure

```
BOOK-INVENTORY/
├── src/                          # Spring Boot Backend
│   ├── main/
│   │   ├── java/com/inventory/
│   │   │   ├── BookInventorySystemApplication.java
│   │   │   ├── controller/
│   │   │   │   └── BookController.java
│   │   │   ├── entity/
│   │   │   │   └── Book.java
│   │   │   ├── repository/
│   │   │   │   └── BookRepository.java
│   │   │   └── service/
│   │   │       └── BookService.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── data.sql
│   └── test/
├── frontend/                     # React Frontend
│   ├── public/
│   │   └── index.html
│   ├── src/
│   │   ├── components/
│   │   │   ├── BookCard.js
│   │   │   ├── BookForm.js
│   │   │   ├── BookList.js
│   │   │   ├── Dashboard.js
│   │   │   └── StockModal.js
│   │   ├── services/
│   │   │   └── api.js
│   │   ├── App.js
│   │   ├── App.css
│   │   ├── index.js
│   │   └── index.css
│   └── package.json
├── pom.xml
└── README.md
```

## Getting Started

### Prerequisites

- **Java 17** or higher
- **Maven 3.6** or higher
- **Node.js 16** or higher
- **npm** or **yarn**

### Installation & Setup

#### 1. Backend Setup (Spring Boot)

```bash
# Navigate to project root
cd BOOK-INVENTORY

# Build the backend
mvn clean install

# Start the Spring Boot server
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

#### 2. Frontend Setup (React)

Open a new terminal window:

```bash
# Navigate to frontend directory
cd BOOK-INVENTORY/frontend

# Install dependencies
npm install

# Start the React development server
npm start
```

The frontend will start on `http://localhost:3000`

### Quick Start (Alternative)

If you have Java and Maven installed but not Node.js, you can still use the REST API directly:

```bash
cd BOOK-INVENTORY
mvn spring-boot:run
```

Then access the API at `http://localhost:8080/api/books` or use the H2 console at `http://localhost:8080/h2-console`

### Database Access

- **H2 Console**: `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:mem:bookdb`
- **Username**: `sa`
- **Password**: (leave empty)

## API Endpoints

### Book Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/books` | Get all books |
| GET | `/api/books/{id}` | Get book by ID |
| GET | `/api/books/isbn/{isbn}` | Get book by ISBN |
| POST | `/api/books` | Create new book |
| PUT | `/api/books/{id}` | Update book |
| DELETE | `/api/books/{id}` | Delete book |

### Search Operations

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/books/search?keyword={keyword}` | Search books by keyword |
| GET | `/api/books/author/{author}` | Get books by author |
| GET | `/api/books/title/{title}` | Get books by title |
| GET | `/api/books/genre/{genre}` | Get books by genre |
| GET | `/api/books/publisher/{publisher}` | Get books by publisher |
| GET | `/api/books/year/{year}` | Get books by publication year |

### Stock Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/books/in-stock` | Get books in stock |
| GET | `/api/books/out-of-stock` | Get books out of stock |
| GET | `/api/books/low-stock?threshold={number}` | Get books with low stock |
| PUT | `/api/books/{id}/quantity?quantity={number}` | Update book quantity |
| PUT | `/api/books/{id}/add-stock?quantity={number}` | Add stock |
| PUT | `/api/books/{id}/remove-stock?quantity={number}` | Remove stock |

## Using the Application

### Web Interface (Recommended)

1. **Dashboard**: View inventory statistics, recent books, and low stock alerts
2. **Books**: Browse, search, and filter your book collection
3. **Add Book**: Add new books to your inventory with detailed information
4. **Stock Management**: Click the box icon on any book card to manage stock levels

### API Usage (Advanced)

#### Create a Book
```bash
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Sample Book",
    "author": "John Doe",
    "isbn": "978-1-234-56789-0",
    "publisher": "Sample Publisher",
    "publicationYear": 2023,
    "genre": "Fiction",
    "quantity": 10,
    "price": 19.99,
    "description": "A sample book for testing"
  }'
```

#### Search Books
```bash
curl http://localhost:8080/api/books/search?keyword=gatsby
```

#### Update Stock
```bash
curl -X PUT http://localhost:8080/api/books/1/add-stock?quantity=5
```

## Book Entity Fields

- **id**: Auto-generated unique identifier
- **title**: Book title (required)
- **author**: Book author (required)
- **isbn**: ISBN number (required, unique)
- **publisher**: Publisher name
- **publicationYear**: Year of publication (required)
- **genre**: Book genre
- **quantity**: Available quantity (required, positive)
- **price**: Book price (required, positive)
- **description**: Book description
- **createdAt**: Creation timestamp
- **updatedAt**: Last update timestamp

## Sample Data

The application comes pre-loaded with 10 sample books including classics like:
- The Great Gatsby
- To Kill a Mockingbird
- 1984
- Harry Potter and the Sorcerer's Stone
- And more...

## Development

### Running Tests
```bash
mvn test
```

### Building JAR
```bash
mvn clean package
```

The JAR file will be created in the `target/` directory.

## Configuration

Key configuration properties in `application.properties`:

- **Server Port**: `server.port=8080`
- **Database**: H2 in-memory database
- **JPA**: Auto-create tables with sample data
- **Logging**: Debug level for development

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is open source and available under the MIT License.

## 👨‍💻 Author

**Your Name**

- 💼 LinkedIn: https://www.linkedin.com/in/ankur-prajapati-5618a1258/
- 📧 Email: prajapatiankur37@gmail.com
- 💻 GitHub:https://github.com/ANKUR-PRAJAPATI/

MADE WITH Made with ❤️ and lots of ☕
