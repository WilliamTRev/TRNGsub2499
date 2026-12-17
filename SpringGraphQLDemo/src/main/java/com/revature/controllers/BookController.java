package com.revature.controllers;

import com.revature.daos.AuthorDAO;
import com.revature.daos.BookDAO;
import com.revature.models.Author;
import com.revature.models.Book;
import graphql.GraphQLError;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.*;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.NoSuchElementException;

/*
 * BookController - the GraphQL "controller" for our app.
 *
 * KEY DIFFERENCES FROM A SPRING MVC REST CONTROLLER:
 *
 *  1) @Controller, NOT @RestController.
 *     We are not returning JSON bodies from URL endpoints ourselves.
 *     Spring GraphQL takes what our methods return and builds the JSON
 *     response, keeping ONLY the fields the client asked for.
 *
 *  2) No @RequestMapping("/books"), no @GetMapping("/{id}"), no URLs at all!
 *     Every GraphQL request goes to ONE endpoint: POST /graphql
 *     Spring decides which method to call by matching the method NAME
 *     to a field name in schema.graphqls (type Query / type Mutation).
 *
 *  3) No @PathVariable / @RequestParam / @RequestBody.
 *     Anything the client passes in is a GraphQL ARGUMENT, read with @Argument.
 *
 *  4) No ResponseEntity / HTTP status codes.
 *     GraphQL nearly always responds with HTTP 200. If something goes wrong,
 *     the error is described in an "errors" array in the JSON response.
 */
@Controller
public class BookController {

    // Constructor injection of the DAOs (same as Spring MVC, nothing new here)
    private final BookDAO bookDAO;
    private final AuthorDAO authorDAO;

    @Autowired
    public BookController(BookDAO bookDAO, AuthorDAO authorDAO) {
        this.bookDAO = bookDAO;
        this.authorDAO = authorDAO;
    }

    // A record in Java is a type of class we can use to quickly model data.
    // It automatically generates boilerplate code like a constructor, getters
    // (named name(), pageCount(), authorId()), equals(), hashCode() and toString().
    //
    // This record matches "input BookInput" in schema.graphqls. Spring GraphQL
    // copies the incoming argument's fields into it by name. It plays the same
    // role as a DTO that you would bind with @RequestBody in Spring MVC.
    record BookInput(String name, int pageCount, int authorId) {}

    // GraphQL query and mutation mappings ------------
    //   query    - used to fetch data from the server (read-only stuff), like GET
    //   mutation - used to modify data on the server (create, update, delete),
    //              like POST/PUT/PATCH/DELETE

    /*
     * @QueryMapping = "this method handles a field of type Query in the schema".
     * The method name (getAllBooks) must match the schema field name (getAllBooks).
     *
     * Notice we return the WHOLE Book objects. If the client only asked for
     * { getAllBooks { name } }, Spring GraphQL throws away everything except
     * "name" before sending the response. That is how GraphQL avoids the
     * over-fetching / oversharing that REST endpoints are prone to.
     */
    @QueryMapping
    public List<Book> getAllBooks() {
        return bookDAO.findAll();
    }

    /*
     * Schema: bookById(bookId: ID): Book
     *
     * @Argument pulls the "bookId" argument out of the GraphQL request.
     * The Java parameter name must match the argument name in the schema
     * (or use @Argument("bookId") to name it explicitly).
     * Spring converts the GraphQL ID (sent as a string) into an int for us.
     *
     * If the book isn't found we throw an exception. The @GraphQlExceptionHandler
     * at the bottom of this class turns it into an entry in the "errors" array
     * of the response, and the "bookById" field comes back as null.
     * No 404, the response is still HTTP 200.
     */
    @QueryMapping
    public Book bookById(@Argument int bookId) {
        return bookDAO.findById(bookId)
                .orElseThrow(() -> new NoSuchElementException("Book with ID " + bookId + " not found."));
    }

    /*
     * @MutationMapping = "this method handles a field of type Mutation in the schema".
     * Schema: createBook(bookInput: BookInput): Book
     *
     * The client sends a BookInput object as the argument, and Spring builds
     * our BookInput record from it. We look up the Author by id, build a Book
     * entity, save it, and return the saved Book (with its generated bookId).
     * The client then picks which fields of the new Book it wants back.
     */
    @MutationMapping
    public Book createBook(@Argument BookInput bookInput) {
        Author a = authorDAO.findById(bookInput.authorId())
                .orElseThrow(() -> new NoSuchElementException("Author with ID " + bookInput.authorId() + " not found."));
        Book b = new Book(bookInput.name(), bookInput.pageCount(), a);
        return bookDAO.save(b);
    }

    /*
     * @SchemaMapping resolves ONE FIELD of ONE TYPE, here the "author" field
     * of "type Book". There is nothing like this in Spring MVC.
     *
     * What does "resolve" mean? GraphQL builds the response field by field.
     * For most fields (name, pageCount, ...) Spring just calls the matching
     * getter on the Book object. For "author", Spring sees this method and calls
     * it instead, passing in the Book (the "parent" object) as the parameter.
     *
     * How does Spring know which type and field this is for?
     *   - the parameter type (Book) -> "type Book" in the schema
     *   - the method name (author)  -> the "author" field
     * (Written out in full, it would be @SchemaMapping(typeName = "Book", field = "author"))
     *
     * IMPORTANT: this method ONLY runs if the client actually asks for author.
     *   { getAllBooks { name } }                       -> never called
     *   { getAllBooks { name author { lastName } } }   -> called once per book
     *
     * In this small demo the Book entity already loads its Author eagerly, so
     * we could just return book.getAuthor(). We look it up anyway to show the
     * pattern you'd use when related data lives somewhere else (another table,
     * another microservice, an external API...), where you only want to pay
     * the cost of fetching it when the client asks for it.
     */
    @SchemaMapping
    public Author author(Book book) {
        return authorDAO.findById(book.getAuthor().getAuthorId()).orElse(null);
    }

    /*
     * @GraphQlExceptionHandler is the GraphQL version of Spring MVC's @ExceptionHandler.
     *
     * Without it, an uncaught exception reaches the client as a vague
     * "INTERNAL_ERROR for <some id>" message. Spring hides the real message on purpose,
     * so internal details don't leak to the client.
     *
     * With it, any NoSuchElementException thrown by a method in this controller is
     * turned into a readable GraphQL error, classified as NOT_FOUND:
     *   { "errors": [ { "message": "Book with ID 99 not found.",
     *                   "extensions": { "classification": "NOT_FOUND" } } ],
     *     "data": { "bookById": null } }
     *
     * MVC equivalent: returning ResponseEntity.status(404).body(...). There's no 404 here,
     * though. The HTTP status is still 200, and the error goes in the "errors" array.
     * (Like @ExceptionHandler, this can also go in a @ControllerAdvice class
     * so it applies to every controller.)
     */
    @GraphQlExceptionHandler
    public GraphQLError handleNotFound(NoSuchElementException e) {
        return GraphQLError.newError()
                .errorType(ErrorType.NOT_FOUND)
                .message(e.getMessage())
                .build();
    }
}
