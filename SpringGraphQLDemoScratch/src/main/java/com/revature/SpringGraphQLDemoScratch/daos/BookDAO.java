package com.revature.SpringGraphQLDemoScratch.daos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.revature.SpringGraphQLDemoScratch.models.Author;
import com.revature.SpringGraphQLDemoScratch.models.Book;

public interface BookDAO extends JpaRepository<Book, Integer> {

    List<Book> findByAuthor(Author author);
    
}
