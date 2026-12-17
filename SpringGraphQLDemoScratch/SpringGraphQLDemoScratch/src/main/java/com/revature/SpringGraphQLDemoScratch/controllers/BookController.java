package com.revature.SpringGraphQLDemoScratch.controllers;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Controller;

import com.revature.SpringGraphQLDemoScratch.daos.AuthorDAO;
import com.revature.SpringGraphQLDemoScratch.daos.BookDAO;
import com.revature.SpringGraphQLDemoScratch.models.Author;
import com.revature.SpringGraphQLDemoScratch.models.Book;

import graphql.GraphQLError;

@Controller
public class BookController {

    private final BookDAO bookDAO;
    private final AuthorDAO authorDAO;

    @Autowired
    public BookController(BookDAO bookDAO, AuthorDAO authorDAO) {
        this.bookDAO = bookDAO;
        this.authorDAO = authorDAO;
    }

    //This record matched "input BookInput"
    
    record BookInput(String name, int pageCount, int authorId){}

    @QueryMapping
    public List<Book> getAllBooks() {
        return bookDAO.findAll();
    }

    @QueryMapping
    public Book bookById(@Argument int bookId) {
        return bookDAO.findById(bookId)
            .orElseThrow(() -> new NoSuchElementException("Book with Id " + bookId +" not found."));
    }

    @SchemaMapping
    public Author author(Book book) {
        int authorId = book.getAuthor().getAuthorId();
        return authorDAO.findById(authorId)
            .orElseThrow(() -> new NoSuchElementException(
                "Author with Id " + authorId + " not found."
            ));
    }

    @GraphQlExceptionHandler
    public GraphQLError handleNotFound(NoSuchElementException e){
        return GraphQLError.newError()
        .errorType(ErrorType.NOT_FOUND)
        .message(e.getMessage())
        .build();
    }


    
}
