import React, { useState } from 'react';
import { bookAPI } from '../services/api';

const StockModal = ({ book, onClose }) => {
  const [operation, setOperation] = useState('add');
  const [quantity, setQuantity] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!quantity || quantity <= 0) {
      setError('Please enter a valid quantity');
      return;
    }

    setLoading(true);
    setError('');
    setSuccess('');

    try {
      const qty = parseInt(quantity);
      let response;

      switch (operation) {
        case 'add':
          response = await bookAPI.addStock(book.id, qty);
          setSuccess(`Added ${qty} units to stock`);
          break;
        case 'remove':
          response = await bookAPI.removeStock(book.id, qty);
          setSuccess(`Removed ${qty} units from stock`);
          break;
        case 'set':
          response = await bookAPI.updateBookQuantity(book.id, qty);
          setSuccess(`Set stock quantity to ${qty}`);
          break;
        default:
          setError('Invalid operation');
          return;
      }

      setQuantity('');
      setTimeout(() => {
        onClose();
      }, 1500);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update stock');
      console.error('Stock update error:', err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h3 className="modal-title">Manage Stock - {book.title}</h3>
          <button className="modal-close" onClick={onClose}>
            <i className="fas fa-times"></i>
          </button>
        </div>
        
        <div className="modal-body">
          <div className="current-stock">
            <div className="stock-display">
              <i className="fas fa-boxes"></i>
              <div>
                <h4>Current Stock</h4>
                <p className="stock-number">{book.quantity} units</p>
              </div>
            </div>
          </div>

          {error && <div className="error">{error}</div>}
          {success && <div className="success">{success}</div>}

          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label className="form-label">Operation</label>
              <select
                className="form-input"
                value={operation}
                onChange={(e) => setOperation(e.target.value)}
              >
                <option value="add">Add Stock</option>
                <option value="remove">Remove Stock</option>
                <option value="set">Set Stock</option>
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">
                {operation === 'set' ? 'New Quantity' : 'Quantity'}
              </label>
              <input
                type="number"
                className="form-input"
                value={quantity}
                onChange={(e) => setQuantity(e.target.value)}
                min="0"
                placeholder={
                  operation === 'add' ? 'Enter quantity to add' :
                  operation === 'remove' ? 'Enter quantity to remove' :
                  'Enter new total quantity'
                }
                required
              />
            </div>

            <div className="operation-preview">
              <div className="preview-item">
                <span>Current:</span>
                <span>{book.quantity}</span>
              </div>
              {quantity && (
                <div className="preview-item">
                  <span>After operation:</span>
                  <span>
                    {operation === 'add' ? book.quantity + parseInt(quantity) :
                     operation === 'remove' ? Math.max(0, book.quantity - parseInt(quantity)) :
                     parseInt(quantity)}
                  </span>
                </div>
              )}
            </div>

            <div className="form-actions">
              <button
                type="submit"
                className="btn btn-primary"
                disabled={loading || !quantity}
              >
                {loading ? (
                  <>
                    <i className="fas fa-spinner fa-spin"></i>
                    Updating...
                  </>
                ) : (
                  <>
                    <i className="fas fa-check"></i>
                    Update Stock
                  </>
                )}
              </button>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={onClose}
                disabled={loading}
              >
                Cancel
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default StockModal;
