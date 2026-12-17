package com.revature.models;

import jakarta.persistence.*;

/*
 * Book - a plain JPA entity, no GraphQL annotations needed.
 *
 * Maps to "type Book" in schema.graphqls:
 *   bookId, name, pageCount -> read straight from the getters below
 *   author                  -> resolved by the @SchemaMapping author(Book) method
 *                              in BookController (only when the client asks for it)
 */
@Entity
@Table(name="books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int bookId;
    private String name;
    private int pageCount;

    // Many books can belong to one author.
    // EAGER = load the Author whenever a Book is loaded.
    // @JoinColumn creates the foreign key column (author_id) in the books table.
    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "authorId")
    private Author author;

    // JPA requires a no-args constructor
    public Book() {}

    public Book(String name, int pageCount, Author author) {
        this.name = name;
        this.pageCount = pageCount;
        this.author = author;
    }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getPageCount() { return pageCount; }
    public void setPageCount(int pageCount) { this.pageCount = pageCount; }
    public Author getAuthor() { return author; }
    public void setAuthor(Author author) { this.author = author; }
}
