import React, { useState, useEffect } from 'react';
import { bookAPI } from '../services/api';

const Dashboard = () => {
  const [stats, setStats] = useState({
    totalBooks: 0,
    inStock: 0,
    outOfStock: 0,
    lowStock: 0
  });
  const [recentBooks, setRecentBooks] = useState([]);
  const [lowStockBooks, setLowStockBooks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      setLoading(true);
      const [allBooks, inStockBooks, outOfStockBooks, lowStockBooks] = await Promise.all([
        bookAPI.getAllBooks(),
        bookAPI.getBooksInStock(),
        bookAPI.getBooksOutOfStock(),
        bookAPI.getBooksWithLowStock(10)
      ]);

      setStats({
        totalBooks: allBooks.data.length,
        inStock: inStockBooks.data.length,
        outOfStock: outOfStockBooks.data.length,
        lowStock: lowStockBooks.data.length
      });

      // Get 5 most recent books
      const sortedBooks = allBooks.data.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));
      setRecentBooks(sortedBooks.slice(0, 5));
      setLowStockBooks(lowStockBooks.data.slice(0, 5));
      
      setError('');
    } catch (err) {
      setError('Failed to fetch dashboard data');
      console.error('Dashboard error:', err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="loading">
        <i className="fas fa-spinner fa-spin"></i>
        Loading dashboard...
      </div>
    );
  }

  if (error) {
    return <div className="error">{error}</div>;
  }

  return (
    <div className="dashboard">
      <div className="mb-6">
        <h2 className="card-title" style={{color: '#FF6B35', fontSize: '2.5rem', textAlign: 'center', marginBottom: '1rem'}}>
          📚 भारतीय साहित्य संग्रह 📚
        </h2>
        <p className="text-muted" style={{textAlign: 'center', fontSize: '1.2rem'}}>
          Welcome to your Indian Literature Collection - A treasure trove of stories from the land of diverse narratives
        </p>
      </div>

      {/* Stats Cards */}
      <div className="grid grid-2 mb-6">
        <div className="card" style={{border: '2px solid #FF6B35', background: 'linear-gradient(135deg, #FFF8E1 0%, #F3E5AB 100%)'}}>
          <div className="card-body text-center">
            <div className="stat-icon">
              <i className="fas fa-book text-primary" style={{fontSize: '2.5rem', color: '#FF6B35'}}></i>
            </div>
            <h3 className="stat-number" style={{color: '#D32F2F', fontSize: '2.5rem'}}>{stats.totalBooks}</h3>
            <p className="stat-label" style={{color: '#2E7D32', fontWeight: 'bold'}}>Total Books</p>
          </div>
        </div>

        <div className="card" style={{border: '2px solid #2E7D32', background: 'linear-gradient(135deg, #E8F5E8 0%, #C8E6C9 100%)'}}>
          <div className="card-body text-center">
            <div className="stat-icon">
              <i className="fas fa-check-circle text-success" style={{fontSize: '2.5rem', color: '#2E7D32'}}></i>
            </div>
            <h3 className="stat-number" style={{color: '#2E7D32', fontSize: '2.5rem'}}>{stats.inStock}</h3>
            <p className="stat-label" style={{color: '#2E7D32', fontWeight: 'bold'}}>In Stock</p>
          </div>
        </div>

        <div className="card" style={{border: '2px solid #FFC107', background: 'linear-gradient(135deg, #FFFDE7 0%, #FFF9C4 100%)'}}>
          <div className="card-body text-center">
            <div className="stat-icon">
              <i className="fas fa-exclamation-triangle text-warning" style={{fontSize: '2.5rem', color: '#F57C00'}}></i>
            </div>
            <h3 className="stat-number" style={{color: '#F57C00', fontSize: '2.5rem'}}>{stats.lowStock}</h3>
            <p className="stat-label" style={{color: '#F57C00', fontWeight: 'bold'}}>Low Stock</p>
          </div>
        </div>

        <div className="card" style={{border: '2px solid #D32F2F', background: 'linear-gradient(135deg, #FFEBEE 0%, #FFCDD2 100%)'}}>
          <div className="card-body text-center">
            <div className="stat-icon">
              <i className="fas fa-times-circle text-danger" style={{fontSize: '2.5rem', color: '#D32F2F'}}></i>
            </div>
            <h3 className="stat-number" style={{color: '#D32F2F', fontSize: '2.5rem'}}>{stats.outOfStock}</h3>
            <p className="stat-label" style={{color: '#D32F2F', fontWeight: 'bold'}}>Out of Stock</p>
          </div>
        </div>
      </div>

      <div className="grid grid-2">
        {/* Recent Books */}
        <div className="card" style={{border: '2px solid #FF6B35', background: 'linear-gradient(135deg, #FFF3E0 0%, #FFE0B2 100%)'}}>
          <div className="card-header" style={{backgroundColor: '#FF6B35', color: 'white'}}>
            <h3 className="card-title" style={{margin: 0}}>🌟 Featured Books 🌟</h3>
          </div>
          <div className="card-body">
            {recentBooks.length > 0 ? (
              <div className="book-list">
                {recentBooks.map(book => (
                  <div key={book.id} className="book-item" style={{borderBottom: '1px solid #FF6B35', padding: '1rem', marginBottom: '1rem'}}>
                    <div className="book-info">
                      <h4 className="book-title" style={{color: '#D32F2F', fontSize: '1.2rem'}}>{book.title}</h4>
                      <p className="book-author" style={{color: '#2E7D32', fontWeight: 'bold'}}>by {book.author}</p>
                      <div className="book-meta">
                        <span className="book-genre" style={{backgroundColor: '#FF6B35', color: 'white', padding: '0.2rem 0.5rem', borderRadius: '10px', fontSize: '0.8rem'}}>{book.genre}</span>
                        <span className={`badge ${book.quantity > 0 ? 'badge-success' : 'badge-danger'}`} style={{backgroundColor: book.quantity > 0 ? '#2E7D32' : '#D32F2F', color: 'white', padding: '0.2rem 0.5rem', borderRadius: '10px', fontSize: '0.8rem'}}>
                          {book.quantity} in stock
                        </span>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-muted text-center">No books found</p>
            )}
          </div>
        </div>

        {/* Low Stock Alert */}
        <div className="card" style={{border: '2px solid #FFC107', background: 'linear-gradient(135deg, #FFF8E1 0%, #F3E5AB 100%)'}}>
          <div className="card-header" style={{backgroundColor: '#FFC107', color: '#333'}}>
            <h3 className="card-title" style={{margin: 0}}>⚠️ Stock Alert ⚠️</h3>
          </div>
          <div className="card-body">
            {lowStockBooks.length > 0 ? (
              <div className="book-list">
                {lowStockBooks.map(book => (
                  <div key={book.id} className="book-item" style={{borderBottom: '1px solid #FFC107', padding: '1rem', marginBottom: '1rem'}}>
                    <div className="book-info">
                      <h4 className="book-title" style={{color: '#F57C00', fontSize: '1.2rem'}}>{book.title}</h4>
                      <p className="book-author" style={{color: '#2E7D32', fontWeight: 'bold'}}>by {book.author}</p>
                      <div className="book-meta">
                        <span className={`badge ${book.quantity === 0 ? 'badge-danger' : 'badge-warning'}`} style={{backgroundColor: book.quantity === 0 ? '#D32F2F' : '#F57C00', color: 'white', padding: '0.2rem 0.5rem', borderRadius: '10px', fontSize: '0.8rem'}}>
                          {book.quantity === 0 ? 'Out of Stock' : `${book.quantity} left`}
                        </span>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-muted text-center" style={{color: '#2E7D32', fontWeight: 'bold', fontSize: '1.1rem'}}>🎉 All books are well stocked! 🎉</p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
