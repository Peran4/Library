-- Authors
INSERT INTO authors (first_name, last_name) VALUES
('George', 'Orwell'),
('J.R.R.', 'Tolkien'),
('Frank', 'Herbert'),
('Ursula', 'Le Guin'),
('Brandon', 'Sanderson'),
('Philip', 'Dick');

-- Tags
INSERT INTO tags (name) VALUES
('Fantasy'),
('Science Fiction'),
('Classic'),
('Adventure'),
('Dystopian'),
('Philosophy');

-- Books
INSERT INTO books (title, description, isbn, status) VALUES
('1984', 'A dystopian novel about totalitarian regime and thought control.', '978-0-452-28423-4', 'AVAILABLE'),
('Dune', 'A sci-fi epic about politics, religion and power on a desert planet.', '978-0-441-17271-9', 'AVAILABLE'),
('The Hobbit', 'Bilbo Baggins goes on an unexpected adventure with a group of dwarves.', '978-0-547-92822-7', 'AVAILABLE'),
('Do Androids Dream of Electric Sheep?', 'A bounty hunter tracks down rogue androids in a post-apocalyptic world.', '978-0-345-40447-3', 'AVAILABLE'),
('The Way of Kings', 'An epic fantasy about knights, magic, and a war that spans the world.', '978-0-7653-2635-5', 'AVAILABLE');

-- Book-Author links
INSERT INTO book_authors (book_id, author_id) VALUES (1, 1);
INSERT INTO book_authors (book_id, author_id) VALUES (2, 3);
INSERT INTO book_authors (book_id, author_id) VALUES (3, 2);
INSERT INTO book_authors (book_id, author_id) VALUES (4, 6);
INSERT INTO book_authors (book_id, author_id) VALUES (5, 5);
INSERT INTO book_authors (book_id, author_id) VALUES (5, 3);

-- Book-Tag links
INSERT INTO book_tags (book_id, tag_id) VALUES (1, 5);
INSERT INTO book_tags (book_id, tag_id) VALUES (1, 3);
INSERT INTO book_tags (book_id, tag_id) VALUES (1, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (2, 2);
INSERT INTO book_tags (book_id, tag_id) VALUES (2, 3);
INSERT INTO book_tags (book_id, tag_id) VALUES (2, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (2, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (3, 1);
INSERT INTO book_tags (book_id, tag_id) VALUES (3, 4);
INSERT INTO book_tags (book_id, tag_id) VALUES (3, 3);
INSERT INTO book_tags (book_id, tag_id) VALUES (4, 2);
INSERT INTO book_tags (book_id, tag_id) VALUES (4, 6);
INSERT INTO book_tags (book_id, tag_id) VALUES (5, 1);
INSERT INTO book_tags (book_id, tag_id) VALUES (5, 4);