-- Seed data, run automatically on startup (spring.sql.init.mode=always).
-- No CREATE TABLE statements are needed: Hibernate already created the
-- "authors" and "books" tables from our @Entity classes (ddl-auto=create-drop).
-- Column names are the snake_case versions of the Java fields (firstName -> first_name).

INSERT INTO authors (first_name, last_name) VALUES ('Stephen', 'King');         -- authorId 1
INSERT INTO authors (first_name, last_name) VALUES ('J.K.', 'Rowling');         -- authorId 2
INSERT INTO authors (first_name, last_name) VALUES ('George R.R.', 'Martin');   -- authorId 3

-- A few starter books so getAllBooks has something to return right away
INSERT INTO books (name, page_count, author_id) VALUES ('The Shining', 447, 1);
INSERT INTO books (name, page_count, author_id) VALUES ('Harry Potter and the Philosopher''s Stone', 223, 2);
INSERT INTO books (name, page_count, author_id) VALUES ('A Game of Thrones', 694, 3);