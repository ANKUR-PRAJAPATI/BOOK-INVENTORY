import React, { useState, useEffect } from 'react';
import { bookAPI } from '../services/api';
import BookCard from './BookCard';
import StockModal from './StockModal';

const BookList = () => {
  const [books, setBooks] = useState([]);
  const [filteredBooks, setFilteredBooks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [searchTerm, setSearchTerm] = useState('');
  const [filterBy, setFilterBy] = useState('all');
  const [selectedBook, setSelectedBook] = useState(null);
  const [showStockModal, setShowStockModal] = useState(false);

  useEffect(() => {
    fetchBooks();
  }, []);

  useEffect(() => {
    filterBooks();
  }, [books, searchTerm, filterBy]);

  const fetchBooks = async () => {
    try {
      setLoading(true);
      const response = await bookAPI.getAllBooks();
      setBooks(response.data);
      setError('');
    } catch (err) {
      setError('Failed to fetch books');
      console.error('Fetch books error:', err);
    } finally {
      setLoading(false);
    }
  };

  const filterBooks = () => {
    let filtered = books;

    // Apply search filter
    if (searchTerm) {
      filtered = filtered.filter(book =>
        book.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
        book.author.toLowerCase().includes(searchTerm.toLowerCase()) ||
        book.genre.toLowerCase().includes(searchTerm.toLowerCase()) ||
        book.publisher.toLowerCase().includes(searchTerm.toLowerCase()) ||
        book.isbn.includes(searchTerm)
      );
    }

    // Apply stock filter
    switch (filterBy) {
      case 'in-stock':
        filtered = filtered.filter(book => book.quantity > 0);
        break;
      case 'out-of-stock':
        filtered = filtered.filter(book => book.quantity === 0);
        break;
      case 'low-stock':
        filtered = filtered.filter(book => book.quantity > 0 && book.quantity <= 5);
        break;
      default:
        break;
    }

    setFilteredBooks(filtered);
  };

  const handleDeleteBook = async (bookId) => {
    if (window.confirm('Are you sure you want to delete this book?')) {
      try {
        await bookAPI.deleteBook(bookId);
        setBooks(books.filter(book => book.id !== bookId));
      } catch (err) {
        setError('Failed to delete book');
        console.error('Delete book error:', err);
      }
    }
  };

  const handleStockUpdate = (book) => {
    setSelectedBook(book);
    setShowStockModal(true);
  };

  const handleStockModalClose = () => {
    setShowStockModal(false);
    setSelectedBook(null);
    fetchBooks(); // Refresh the list
  };

  const handleExportCsv = async () => {
    try {
      const response = await bookAPI.exportBooks();
      const blob = new Blob([response.data], { type: 'text/csv;charset=utf-8;' });
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', 'books.csv');
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);
    } catch (err) {
      console.error('Export CSV error:', err);
      setError('Failed to export CSV');
    }
  };

  if (loading) {
    return (
      <div className="loading">
        <i className="fas fa-spinner fa-spin"></i>
        Loading books...
      </div>
    );
  }

  return (
    <div className="book-list-container">
      <div className="mb-6 flex-between">
        <h2 className="card-title">Book Inventory</h2>
        <div className="flex gap-2">
          <button className="btn" onClick={handleExportCsv}>
            <i className="fas fa-file-csv" style={{ marginRight: '8px' }}></i>
            Export CSV
          </button>
        </div>
      </div>
      <div className="mb-2">
        <p className="text-muted">Manage your book collection</p>
      </div>

      {error && <div className="error">{error}</div>}

      {/* Search and Filter Controls */}
      <div className="card mb-6">
        <div className="card-body">
          <div className="search-controls">
            <div className="search-box">
              <i className="fas fa-search search-icon"></i>
              <input
                type="text"
                className="search-input"
                placeholder="Search books by title, author, genre, publisher, or ISBN..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
              />
            </div>
            
            <div className="filter-controls">
              <select
                className="form-input"
                value={filterBy}
                onChange={(e) => setFilterBy(e.target.value)}
              >
                <option value="all">All Books</option>
                <option value="in-stock">In Stock</option>
                <option value="out-of-stock">Out of Stock</option>
                <option value="low-stock">Low Stock (≤5)</option>
              </select>
            </div>
          </div>
        </div>
      </div>

      {/* Results Summary */}
      <div className="results-summary mb-4">
        <p className="text-muted">
          Showing {filteredBooks.length} of {books.length} books
        </p>
      </div>

      {/* Books Grid */}
      {filteredBooks.length > 0 ? (
        <div className="grid grid-3">
          {filteredBooks.map(book => (
            <BookCard
              key={book.id}
              book={book}
              onDelete={handleDeleteBook}
              onStockUpdate={handleStockUpdate}
            />
          ))}
        </div>
      ) : (
        <div className="card">
          <div className="card-body text-center">
            <i className="fas fa-search text-muted" style={{ fontSize: '48px', marginBottom: '16px' }}></i>
            <h3>No books found</h3>
            <p className="text-muted">
              {searchTerm || filterBy !== 'all' 
                ? 'Try adjusting your search or filter criteria'
                : 'Start by adding some books to your inventory'
              }
            </p>
          </div>
        </div>
      )}

      {/* Stock Management Modal */}
      {showStockModal && selectedBook && (
        <StockModal
          book={selectedBook}
          onClose={handleStockModalClose}
        />
      )}
    </div>
  );
};

export default BookList;
