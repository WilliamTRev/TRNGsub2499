package com.revature.SpringGraphQLDemoScratch.daos;

import org.springframework.data.jpa.repository.JpaRepository;
import com.revature.SpringGraphQLDemoScratch.models.Author;
import org.springframework.stereotype.Repository;


@Repository
public interface AuthorDAO extends JpaRepository<Author, Integer>{

    /* AuthorDAO - a Spring Data JPA repository for Author entities.
    Same as in Spring MVC App
    We get findAll(), findById(), save(), etc. for free from JpaRepsitory


    */
    
} 

    


    

