INSERT INTO books (title, author, isbn, publisher, publication_year, genre, quantity, price, description, created_at, updated_at) VALUES
('Gitanjali', 'Rabindranath Tagore', '978-81-7223-467-1', 'Rupa Publications', 1910, 'Poetry', 25, 9.99, 'A collection of poems that won Tagore the Nobel Prize in Literature', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('The Guide', 'R.K. Narayan', '978-81-7223-467-2', 'Indian Thought Publications', 1958, 'Fiction', 18, 12.99, 'A story about a tourist guide who becomes a spiritual guide', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Midnight''s Children', 'Salman Rushdie', '978-81-7223-467-3', 'Jonathan Cape', 1981, 'Magical Realism', 22, 16.99, 'A novel about children born at the midnight hour of India''s independence', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('The God of Small Things', 'Arundhati Roy', '978-81-7223-467-4', 'India Ink', 1997, 'Fiction', 15, 14.99, 'A story of forbidden love and social constraints in Kerala', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('A Suitable Boy', 'Vikram Seth', '978-81-7223-467-5', 'Phoenix House', 1993, 'Historical Fiction', 12, 24.99, 'A sweeping tale of post-independence India', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Train to Pakistan', 'Khushwant Singh', '978-81-7223-467-6', 'Ravi Dayal Publisher', 1956, 'Historical Fiction', 20, 13.99, 'A story set during the partition of India', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Wings of Fire', 'A.P.J. Abdul Kalam', '978-81-7223-467-7', 'Universities Press', 1999, 'Autobiography', 30, 11.99, 'The autobiography of India''s former President and missile scientist', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('The White Tiger', 'Aravind Adiga', '978-81-7223-467-8', 'Atlantic Books', 2008, 'Fiction', 16, 15.99, 'A story about class struggle and corruption in modern India', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Interpreter of Maladies', 'Jhumpa Lahiri', '978-81-7223-467-9', 'Houghton Mifflin', 1999, 'Short Stories', 14, 13.99, 'Pulitzer Prize-winning collection of short stories', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Shantaram', 'Gregory David Roberts', '978-81-7223-468-0', 'Scribe Publications', 2003, 'Adventure Fiction', 10, 18.99, 'A novel based on the author''s experiences in India', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('The Palace of Illusions', 'Chitra Banerjee Divakaruni', '978-81-7223-468-1', 'Doubleday', 2008, 'Mythological Fiction', 19, 16.99, 'A retelling of the Mahabharata from Draupadi''s perspective', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Sacred Games', 'Vikram Chandra', '978-81-7223-468-2', 'Faber & Faber', 2006, 'Crime Fiction', 8, 19.99, 'A sprawling crime saga set in Mumbai', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('The Inheritance of Loss', 'Kiran Desai', '978-81-7223-468-3', 'Atlantic Monthly Press', 2006, 'Fiction', 11, 15.99, 'Booker Prize-winning novel about identity and belonging', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Malgudi Days', 'R.K. Narayan', '978-81-7223-468-4', 'Indian Thought Publications', 1943, 'Short Stories', 24, 12.99, 'Collection of short stories set in the fictional town of Malgudi', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Kane and Abel', 'Jeffrey Archer', '978-81-7223-468-5', 'Hodder & Stoughton', 1979, 'Fiction', 17, 14.99, 'A tale of ambition and rivalry spanning decades', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample users
INSERT INTO users (username, email, password, first_name, last_name, role, is_active, created_at, updated_at) VALUES
('admin', 'admin@library.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi', 'System', 'Administrator', 'ADMIN', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('staff1', 'staff1@library.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi', 'Library', 'Staff', 'STAFF', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('user1', 'user1@library.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi', 'John', 'Doe', 'VIEWER', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('user2', 'user2@library.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi', 'Jane', 'Smith', 'VIEWER', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
