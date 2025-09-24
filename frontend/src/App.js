import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom';
import BookList from './components/BookList';
import BookForm from './components/BookForm';
import Dashboard from './components/Dashboard';
import './App.css';

function App() {
  const [activeTab, setActiveTab] = useState('dashboard');

  return (
    <div className="App">
      <header className="app-header">
        <div className="container">
          <div className="flex-between">
            <div className="flex gap-4">
              <h1 className="app-title">
                <span className="book-icon" role="img" aria-label="Book Icon">📚</span>
                भारतीय साहित्य संग्रह
                <span style={{fontSize: '16px', fontWeight: '400', opacity: '0.8', marginLeft: '8px'}}>
                  (Indian Literature Collection)
                </span>
              </h1>
            </div>
            <nav className="nav-tabs">
              <button 
                className={`nav-tab ${activeTab === 'dashboard' ? 'active' : ''}`}
                onClick={() => setActiveTab('dashboard')}
              >
                <i className="fas fa-chart-bar"></i>
                Dashboard
              </button>
              <button 
                className={`nav-tab ${activeTab === 'books' ? 'active' : ''}`}
                onClick={() => setActiveTab('books')}
              >
                <i className="fas fa-list"></i>
                Books
              </button>
              <button 
                className={`nav-tab ${activeTab === 'add' ? 'active' : ''}`}
                onClick={() => setActiveTab('add')}
              >
                <i className="fas fa-plus"></i>
                Add Book
              </button>
            </nav>
          </div>
        </div>
      </header>

      <main className="main-content">
        <div className="container">
          {activeTab === 'dashboard' && <Dashboard />}
          {activeTab === 'books' && <BookList />}
          {activeTab === 'add' && <BookForm />}
        </div>
      </main>
    </div>
  );
}

export default App;
