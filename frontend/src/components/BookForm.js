import React, { useState } from 'react';
import { bookAPI } from '../services/api';

const BookForm = ({ book, onClose, onSuccess }) => {
  const [formData, setFormData] = useState({
    title: book?.title || '',
    author: book?.author || '',
    isbn: book?.isbn || '',
    publisher: book?.publisher || '',
    publicationYear: book?.publicationYear || '',
    genre: book?.genre || '',
    quantity: book?.quantity || '',
    price: book?.price || '',
    description: book?.description || ''
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    setSuccess('');

    try {
      // Convert numeric fields
      const bookData = {
        ...formData,
        publicationYear: parseInt(formData.publicationYear),
        quantity: parseInt(formData.quantity),
        price: parseFloat(formData.price)
      };

      if (book?.id) {
        // Update existing book
        await bookAPI.updateBook(book.id, bookData);
        setSuccess('Book updated successfully!');
      } else {
        // Create new book
        await bookAPI.createBook(bookData);
        setSuccess('Book added successfully!');
        // Reset form for new book
        setFormData({
          title: '',
          author: '',
          isbn: '',
          publisher: '',
          publicationYear: '',
          genre: '',
          quantity: '',
          price: '',
          description: ''
        });
      }

      if (onSuccess) {
        onSuccess();
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save book');
      console.error('Save book error:', err);
    } finally {
      setLoading(false);
    }
  };

  const currentYear = new Date().getFullYear();

  return (
    <div className="book-form-container">
      <div className="mb-6">
        <h2 className="card-title">
          {book?.id ? 'Edit Book' : 'Add New Book'}
        </h2>
        <p className="text-muted">
          {book?.id ? 'Update book information' : 'Add a new book to your inventory'}
        </p>
      </div>

      {error && <div className="error">{error}</div>}
      {success && <div className="success">{success}</div>}

      <div className="card">
        <div className="card-body">
          <form onSubmit={handleSubmit}>
            <div className="grid grid-2">
              <div className="form-group">
                <label className="form-label">
                  Title <span className="required">*</span>
                </label>
                <input
                  type="text"
                  name="title"
                  className="form-input"
                  value={formData.title}
                  onChange={handleChange}
                  required
                  placeholder="Enter book title"
                />
              </div>

              <div className="form-group">
                <label className="form-label">
                  Author <span className="required">*</span>
                </label>
                <input
                  type="text"
                  name="author"
                  className="form-input"
                  value={formData.author}
                  onChange={handleChange}
                  required
                  placeholder="Enter author name"
                />
              </div>

              <div className="form-group">
                <label className="form-label">
                  ISBN <span className="required">*</span>
                </label>
                <input
                  type="text"
                  name="isbn"
                  className="form-input"
                  value={formData.isbn}
                  onChange={handleChange}
                  required
                  placeholder="Enter ISBN (e.g., 978-0-123456-78-9)"
                />
              </div>

              <div className="form-group">
                <label className="form-label">Publisher</label>
                <input
                  type="text"
                  name="publisher"
                  className="form-input"
                  value={formData.publisher}
                  onChange={handleChange}
                  placeholder="Enter publisher name"
                />
              </div>

              <div className="form-group">
                <label className="form-label">
                  Publication Year <span className="required">*</span>
                </label>
                <input
                  type="number"
                  name="publicationYear"
                  className="form-input"
                  value={formData.publicationYear}
                  onChange={handleChange}
                  required
                  min="1000"
                  max={currentYear}
                  placeholder="Enter publication year"
                />
              </div>

              <div className="form-group">
                <label className="form-label">Genre</label>
                <select
                  name="genre"
                  className="form-input"
                  value={formData.genre}
                  onChange={handleChange}
                >
                  <option value="">Select genre</option>
                  <option value="Fiction">Fiction</option>
                  <option value="Non-Fiction">Non-Fiction</option>
                  <option value="Mystery">Mystery</option>
                  <option value="Romance">Romance</option>
                  <option value="Science Fiction">Science Fiction</option>
                  <option value="Fantasy">Fantasy</option>
                  <option value="Biography">Biography</option>
                  <option value="History">History</option>
                  <option value="Self-Help">Self-Help</option>
                  <option value="Business">Business</option>
                  <option value="Technology">Technology</option>
                  <option value="Children">Children</option>
                  <option value="Young Adult">Young Adult</option>
                  <option value="Poetry">Poetry</option>
                  <option value="Drama">Drama</option>
                  <option value="Other">Other</option>
                </select>
              </div>

              <div className="form-group">
                <label className="form-label">
                  Quantity <span className="required">*</span>
                </label>
                <input
                  type="number"
                  name="quantity"
                  className="form-input"
                  value={formData.quantity}
                  onChange={handleChange}
                  required
                  min="0"
                  placeholder="Enter quantity"
                />
              </div>

              <div className="form-group">
                <label className="form-label">
                  Price <span className="required">*</span>
                </label>
                <input
                  type="number"
                  name="price"
                  className="form-input"
                  value={formData.price}
                  onChange={handleChange}
                  required
                  min="0"
                  step="0.01"
                  placeholder="Enter price (e.g., 19.99)"
                />
              </div>
            </div>

            <div className="form-group">
              <label className="form-label">Description</label>
              <textarea
                name="description"
                className="form-textarea"
                value={formData.description}
                onChange={handleChange}
                placeholder="Enter book description (optional)"
                rows="4"
              />
            </div>

            <div className="form-actions">
              <button
                type="submit"
                className="btn btn-primary"
                disabled={loading}
              >
                {loading ? (
                  <>
                    <i className="fas fa-spinner fa-spin"></i>
                    {book?.id ? 'Updating...' : 'Adding...'}
                  </>
                ) : (
                  <>
                    <i className="fas fa-save"></i>
                    {book?.id ? 'Update Book' : 'Add Book'}
                  </>
                )}
              </button>
              
              {onClose && (
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={onClose}
                  disabled={loading}
                >
                  Cancel
                </button>
              )}
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default BookForm;
