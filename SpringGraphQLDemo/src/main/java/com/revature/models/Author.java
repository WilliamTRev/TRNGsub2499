package com.revature.models;

import jakarta.persistence.*;

/*
 * Author - a plain JPA entity, exactly like you'd write for Spring MVC.
 * GraphQL doesn't need any special annotations on our models!
 *
 * How it connects to GraphQL: "type Author" in schema.graphqls has fields
 * authorId, firstName, lastName. When building a response, Spring GraphQL
 * fills each field by calling the matching getter (getAuthorId(), getFirstName()...).
 * So the schema field names must line up with the Java property names.
 */
@Entity
@Table(name="authors")
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // DB auto-generates the id
    private int authorId;     // column: author_id (Spring converts camelCase to snake_case)
    private String firstName; // column: first_name
    private String lastName;  // column: last_name

    // JPA requires a no-args constructor
    public Author() {}

    public Author(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public Author(int authorId, String firstName, String lastName) {
        this.authorId = authorId;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    // Getters are what Spring GraphQL uses to read field values for the response
    public int getAuthorId() { return authorId; }
    public void setAuthorId(int authorId) { this.authorId = authorId; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    @Override
    public String toString() {
        return "Author{authorId=" + authorId + ", firstName='" + firstName + "', lastName='" + lastName + "'}";
    }
}
