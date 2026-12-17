package com.revature.daos;

import com.revature.models.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/*
 * AuthorDAO - a Spring Data JPA repository for Author entities.
 * Same as in any Spring MVC app: GraphQL does not change the data layer.
 * We get findAll(), findById(), save(), etc. for free from JpaRepository.
 */
@Repository
public interface AuthorDAO extends JpaRepository<Author, Integer> {}
