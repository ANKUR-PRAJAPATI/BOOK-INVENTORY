import React from 'react';

const BookCard = ({ book, onDelete, onStockUpdate }) => {
  const getStockBadge = (quantity) => {
    if (quantity === 0) {
      return <span className="badge badge-danger">Out of Stock</span>;
    } else if (quantity <= 5) {
      return <span className="badge badge-warning">Low Stock</span>;
    } else {
      return <span className="badge badge-success">In Stock</span>;
    }
  };

  const formatPrice = (price) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD'
    }).format(price);
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  };

  return (
    <div className="card book-card">
      <div className="card-body">
        <div className="book-header">
          <h3 className="book-title">{book.title}</h3>
          <div className="book-actions">
            <button
              className="btn-icon"
              onClick={() => onStockUpdate(book)}
              title="Manage Stock"
            >
              <i className="fas fa-boxes"></i>
            </button>
            <button
              className="btn-icon btn-danger"
              onClick={() => onDelete(book.id)}
              title="Delete Book"
            >
              <i className="fas fa-trash"></i>
            </button>
          </div>
        </div>

        <div className="book-meta">
          <p className="book-author">
            <i className="fas fa-user"></i>
            {book.author}
          </p>
          <p className="book-isbn">
            <i className="fas fa-barcode"></i>
            {book.isbn}
          </p>
        </div>

        <div className="book-details">
          <div className="detail-row">
            <span className="detail-label">Genre:</span>
            <span className="detail-value">{book.genre || 'N/A'}</span>
          </div>
          <div className="detail-row">
            <span className="detail-label">Publisher:</span>
            <span className="detail-value">{book.publisher || 'N/A'}</span>
          </div>
          <div className="detail-row">
            <span className="detail-label">Year:</span>
            <span className="detail-value">{book.publicationYear}</span>
          </div>
          <div className="detail-row">
            <span className="detail-label">Price:</span>
            <span className="detail-value price">{formatPrice(book.price)}</span>
          </div>
        </div>

        {book.description && (
          <div className="book-description">
            <p>{book.description}</p>
          </div>
        )}

        <div className="book-footer">
          <div className="stock-info">
            {getStockBadge(book.quantity)}
            <span className="quantity">Qty: {book.quantity}</span>
          </div>
          <div className="book-dates">
            <small className="text-muted">
              Added: {formatDate(book.createdAt)}
            </small>
          </div>
        </div>
      </div>
    </div>
  );
};

export default BookCard;
