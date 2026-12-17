package com.revature.SpringGraphQLDemoScratch.models;

import jakarta.persistence.*;

@Entity
@Table(name="Books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int bookId;
    private String name;
    private int pageCount;

    // Many books can belong to one author.
    // EAGER = load the Author whenever a Book is loaded
    // @JoinColumn creates the foreign key column (author_id) in the books table.
    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name="authorId")
    private Author author;
    
    public Book() {
    }

    public Book(int bookId, String name, int pageCount) {
        this.bookId = bookId;
        this.name = name;
        this.pageCount = pageCount;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPageCount() {
        return pageCount;
    }

    public void setPageCount(int pageCount) {
        this.pageCount = pageCount;
    }

    public Author getAuthor() {
        return author;
    }

    public void setAuthor(Author author) {
        this.author = author;
    }

    

    
    
}
