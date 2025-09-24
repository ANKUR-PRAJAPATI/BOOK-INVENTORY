import axios from 'axios';

export const API_BASE_URL = 'http://localhost:8080';

const api = axios.create({
  baseURL: API_BASE_URL,
  // Credentials are not needed for this API; disabling simplifies CORS
  withCredentials: false,
  headers: {
    'Content-Type': 'application/json',
    'Accept': 'application/json'
  },
});

export const bookAPI = {
  // Get all books
  getAllBooks: () => api.get('/api/books'),
  
  // Get book by ID
  getBookById: (id) => api.get(`/api/books/${id}`),
  
  // Get book by ISBN
  getBookByIsbn: (isbn) => api.get(`/api/books/isbn/${isbn}`),
  
  // Create new book
  createBook: (book) => api.post('/api/books', book),
  
  // Update book
  updateBook: (id, book) => api.put(`/api/books/${id}`, book),
  
  // Delete book
  deleteBook: (id) => api.delete(`/api/books/${id}`),
  
  // Search books
  searchBooks: (keyword) => api.get(`/api/books/search?keyword=${encodeURIComponent(keyword)}`),
  
  // Get books by author
  getBooksByAuthor: (author) => api.get(`/api/books/author/${encodeURIComponent(author)}`),
  
  // Get books by title
  getBooksByTitle: (title) => api.get(`/api/books/title/${encodeURIComponent(title)}`),
  
  // Get books by genre
  getBooksByGenre: (genre) => api.get(`/api/books/genre/${encodeURIComponent(genre)}`),
  
  // Get books by publisher
  getBooksByPublisher: (publisher) => api.get(`/api/books/publisher/${encodeURIComponent(publisher)}`),
  
  // Get books by year
  getBooksByYear: (year) => api.get(`/api/books/year/${year}`),
  
  // Stock management
  getBooksInStock: () => api.get('/api/books/in-stock'),
  getBooksOutOfStock: () => api.get('/api/books/out-of-stock'),
  getBooksWithLowStock: (threshold = 5) => api.get(`/api/books/low-stock?threshold=${threshold}`),
  
  // Export CSV
  exportBooks: () => api.get('/api/books/export', { responseType: 'blob' }),
  
  // Update quantity
  updateBookQuantity: (id, quantity) => api.put(`/api/books/${id}/quantity?quantity=${quantity}`),
  addStock: (id, quantity) => api.put(`/api/books/${id}/add-stock?quantity=${quantity}`),
  removeStock: (id, quantity) => api.put(`/api/books/${id}/remove-stock?quantity=${quantity}`),
};

export default bookAPI;
