package com.revature.daos;

import com.revature.models.Book;
import com.revature.models.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/*
 * BookDAO - a Spring Data JPA repository for Book entities.
 *
 * NOTHING HERE IS GRAPHQL-SPECIFIC! This is exactly the same DAO you'd write
 * for a Spring MVC REST app. GraphQL only changes the web layer (the controller
 * and the schema). The models, DAOs and database stay the same.
 *
 * JpaRepository<Book, Integer> = repository for the Book entity, whose @Id is an Integer.
 * Extending it gives us findAll(), findById(), save(), deleteById() etc. for free.
 */
@Repository
public interface BookDAO extends JpaRepository<Book, Integer> {

    // A "derived query": Spring Data reads the method name and writes the SQL for us
    // (SELECT * FROM books WHERE author_id = ?). Not used by the GraphQL schema yet,
    // but handy if you want to add a "booksByAuthor" query as an exercise.
    List<Book> findByAuthor(Author author);
}
