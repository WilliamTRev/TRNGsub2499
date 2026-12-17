# Spring GraphQL Live-Coding Lecture Guide

This is a step-by-step order for building `SpringGraphQLDemo` live in front of students, with talking points for each step. The main theme is **how GraphQL is different from the Spring MVC REST APIs they already know.**

Estimated time: 60–90 minutes.

---

## Before class

- **JDK 21 is required** (`<java.version>21</java.version>` in the pom). If your `JAVA_HOME` points at JDK 17, switch the IntelliJ project SDK to 21 (`File > Project Structure > SDK`).
- **No database setup.** The app uses an in-memory H2 database. Hibernate creates the tables from the `@Entity` classes, and `data.sql` seeds the data on every startup. There's nothing to run in DBeaver.
- Bookmarks to have ready:
  - GraphiQL (in-browser query tool): http://localhost:8080/graphiql
  - H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:testdb`, user `sa`, no password)
- Optionally have one of their earlier REST controllers open in another tab to compare against.

---

## Step 0: The "why" (whiteboard, no code), about 10 min

Start with a problem they already have with REST:

> "Say a mobile app needs only the *titles* of all books. Our REST endpoint `GET /books` sends back every field of every book: ids, page counts, the whole author object... That's **over-fetching**. Now say a page needs a book *and* its author *and* the author's other books. In REST that's often 2–3 separate requests. That's **under-fetching**."

Then introduce GraphQL:

- GraphQL is a **query language for APIs** (built at Facebook in 2012 and open-sourced in 2015). It is **not** a database and has nothing to do with SQL.
- The **client** says exactly which fields it wants, and the server returns **exactly that shape**, nothing more.
- Draw this comparison on the board:

| | Spring MVC REST | GraphQL |
|---|---|---|
| Endpoints | Many URLs (`/books`, `/books/{id}`, `/authors`...) | **One** URL: `POST /graphql` |
| Who decides the response shape? | The server | The **client** |
| Picking the operation | HTTP verb + URL | `query` (read) / `mutation` (write) in the request body |
| API contract | Spread across controller methods (maybe Swagger docs) | One strongly-typed **schema** file |
| Errors | HTTP status codes (404, 400, 500) | Almost always **HTTP 200**, with an `errors` array in the JSON |
| Passing input | `@PathVariable`, `@RequestParam`, `@RequestBody` | `@Argument` |
| Fetching related data | Extra endpoints or bigger DTOs | Nested fields in the same query |

> Repeat the note from the main class: *their projects are REST APIs*. GraphQL is something they'll see in industry, not something to retrofit into their projects.

---

## Step 1: Project setup (`pom.xml`), about 5 min

Show the dependencies (or generate the project from start.spring.io live):

- `spring-boot-starter-graphql`: **the new one.** Point it out.
- `spring-boot-starter-webmvc`: still needed! GraphQL requests travel over plain HTTP, and Spring GraphQL's `/graphql` endpoint runs *on top of* Spring MVC.
- `spring-boot-starter-data-jpa` + `h2` + `spring-boot-h2console`: same data layer they've used before.

**Talking point:** "GraphQL replaces the *web layer* of the app. Everything underneath, the entities, DAOs and database, stays exactly the same as in a REST app."

---

## Step 2: `application.properties`, about 5 min

File: [src/main/resources/application.properties](src/main/resources/application.properties)

Write the H2/JPA properties first (they've seen these before; go quickly), then the one GraphQL-specific line:

```properties
spring.graphql.graphiql.enabled=true
```

**Talking points:**
- `ddl-auto=create-drop`: Hibernate builds the tables from our entities, so there's no `CREATE TABLE` script.
- `spring.sql.init.mode=always` + `defer-datasource-initialization=true`: run `data.sql` **after** Hibernate creates the tables.
- `graphiql.enabled`: turns on an in-browser query editor at `/graphiql`. "Think of it as Postman built into the app, and it autocompletes from our schema."
- Notice there's **no** setting for the endpoint URL. It defaults to `/graphql`, and that's the **only** endpoint we'll have.

---

## Step 3: Models (`Author`, then `Book`), about 10 min

Files: [Author.java](src/main/java/com/revature/models/Author.java), [Book.java](src/main/java/com/revature/models/Book.java)

Write `Author` first (no relationships), then `Book` with its `@ManyToOne` author.

**Talking points:**
- These are **ordinary JPA entities**. There are no GraphQL annotations anywhere on them.
- Later, GraphQL will read field values through the **getters**, so the getter names have to line up with the field names we put in the schema (`getPageCount()` ↔ `pageCount`).
- Column naming: `pageCount` becomes `page_count` in the database (relevant for `data.sql`).

---

## Step 4: DAOs + `data.sql` + main class, about 5 min

Files: [AuthorDAO.java](src/main/java/com/revature/daos/AuthorDAO.java), [BookDAO.java](src/main/java/com/revature/daos/BookDAO.java), [data.sql](src/main/resources/data.sql), [SpringGraphQlDemoApplication.java](src/main/java/com/revature/SpringGraphQLDemo/SpringGraphQlDemoApplication.java)

- The DAOs are plain `JpaRepository` interfaces, **identical** to REST.
- `data.sql` seeds 3 authors and 3 books.
- Main class: `@ComponentScan` / `@EntityScan` / `@EnableJpaRepositories` are needed because the main class sits in `com.revature.SpringGraphQLDemo`, a *sibling* of the other packages instead of their parent.

**Checkpoint:** run the app, open the H2 console, and `SELECT * FROM books;`. "The data layer works. Now for the part that's actually new."

---

## Step 5: The schema (`schema.graphqls`), about 15 min ⭐ biggest new concept

File: [src/main/resources/graphql/schema.graphqls](src/main/resources/graphql/schema.graphqls)

Build it up in this order, explaining each part as you write it.

**5a. The output types first.** These mirror the entities:

```graphql
type Author {
    authorId: ID
    firstName: String
    lastName: String
}

type Book {
    bookId: ID
    name: String
    pageCount: Int
    author: Author
}
```

- Built-in scalar types: `String`, `Int`, `Float`, `Boolean`, `ID`.
- `author: Author` is a **nested object**. The client will be able to choose whether to include it.

**5b. The `Query` type (the read entry points):**

```graphql
type Query {
    getAllBooks: [Book]
    bookById(bookId: ID!): Book
}
```

- `[Book]` = a list of books.
- `(bookId: ID!)` = an **argument**. `!` = required / non-null.
- **MVC comparison:** each field in `type Query` plays the role of a `@GetMapping`, except it has no URL. It's just a name.

**5c. The input type and the `Mutation` type (the write entry points):**

```graphql
input BookInput {
    name: String
    pageCount: Int
    authorId: Int
}

type Mutation {
    createBook(bookInput: BookInput): Book
}
```

- `input` vs `type`: `input` describes data coming **in** (like a `@RequestBody` DTO), and `type` describes data going **out**.
- Mutations are the `POST`/`PUT`/`DELETE` equivalents. A mutation still returns a `Book`, so the client chooses which fields of the new book it gets back.

**Talking point:** "This file *is* the API documentation. In REST, the contract is scattered across controller methods and maybe Swagger. Here it's one typed file, and Spring checks our Java code against it on startup."

**Checkpoint (optional, but a great teaching moment):** run the app *now*, before the controller exists. In the console, find the **"GraphQL schema inspection"** log. It lists `getAllBooks`, `bookById` and `createBook` as **unmapped fields**. Spring is telling us the schema promises things that no Java code delivers yet.

---

## Step 6: The controller (`BookController`), about 20 min ⭐

File: [src/main/java/com/revature/controllers/BookController.java](src/main/java/com/revature/controllers/BookController.java)

Write it one method at a time and test each one in GraphiQL before moving on.

### 6a. Class shell + constructor injection

```java
@Controller
public class BookController { ... }
```

- **`@Controller`, not `@RestController`!** We aren't writing response bodies for URL endpoints. Spring GraphQL builds the JSON and trims it down to the fields the client asked for.
- There's **no `@RequestMapping`** on the class because there are no URLs.
- Constructor injection of the DAOs is the same as before.

### 6b. `@QueryMapping getAllBooks()`

```java
@QueryMapping
public List<Book> getAllBooks() {
    return bookDAO.findAll();
}
```

- `@QueryMapping` = "handles a field of `type Query`". The connection is made by **method name** = schema field name.
- We return **complete** `Book` objects, and GraphQL throws away the fields that weren't requested.

**Demo in GraphiQL.** Restart, then run these back to back:

```graphql
{ getAllBooks { name } }
```
```graphql
{ getAllBooks { bookId name pageCount author { firstName lastName } } }
```

> "**Same endpoint, same Java method, two different response shapes.** The client chose the shape. That's GraphQL's main selling point."

Open the browser DevTools Network tab and show that both are a `POST /graphql` with the query in the JSON body.

### 6c. `@QueryMapping bookById(@Argument int bookId)`

- `@Argument` replaces `@PathVariable` / `@RequestParam`. The Java parameter name matches the schema argument name.
- Spring converts the GraphQL `ID` (sent as a string) into an `int`.
- Mention the `!`: since `int` can't be null, the schema makes the argument required (`ID!`). If you leave off the `!`, the schema-inspection log reports an "Argument nullness" warning.

```graphql
{ bookById(bookId: 2) { name author { lastName } } }
```

### 6d. `@MutationMapping createBook(@Argument BookInput bookInput)` + the `record`

- Introduce the Java `record` as a short way to write an immutable DTO. Spring fills it from the `input BookInput` by field name.
- MVC comparison: `@PostMapping` + `@RequestBody BookDTO` becomes `@MutationMapping` + `@Argument BookInput`.

```graphql
mutation {
  createBook(bookInput: { name: "It", pageCount: 1138, authorId: 1 }) {
    bookId
    name
    author { lastName }
  }
}
```

Then re-run `getAllBooks` to show the new book. (Mention that it disappears on restart because H2 is in-memory.)

### 6e. `@SchemaMapping author(Book book)`: field resolvers ⭐ (no MVC equivalent)

```java
@SchemaMapping
public Author author(Book book) { ... }
```

- GraphQL builds the response **field by field**. Most fields come from getters, but `@SchemaMapping` lets us write a custom **resolver** for one field of one type.
- Spring works out `type Book`, field `author` from the **parameter type** (`Book`) and the **method name** (`author`). The long form is `@SchemaMapping(typeName = "Book", field = "author")`.
- **It runs only when the client asks for `author`.** Prove it: with `spring.jpa.show-sql=true`, run `{ getAllBooks { name } }` and then `{ getAllBooks { name author { lastName } } }`, and compare the SQL printed in the console. The second query prints extra `select ... from authors` lines.
- Be honest with the class: in this demo, `Book` already loads its author eagerly, so this resolver is redundant. Its real use is when related data is expensive or lives elsewhere, like another table, another microservice or a third-party API.
- Advanced aside, if time allows: one author lookup *per book* is the classic **N+1 problem**. Spring GraphQL fixes it with `@BatchMapping`.

### 6f. `@GraphQlExceptionHandler`: errors work differently

First show what happens **without** the handler (comment it out):

```graphql
{ bookById(bookId: 99) { name } }
```

You get `"INTERNAL_ERROR for <uuid>"`, and it's still **HTTP 200**. Spring hides the exception message on purpose so internal details don't leak.

Then uncomment the handler and re-run. Now you get `"Book with ID 99 not found."` with `"classification": "NOT_FOUND"`, and `"data": { "bookById": null }`.

**Talking points:**
- `@GraphQlExceptionHandler` ↔ `@ExceptionHandler` in MVC (and both can live in a `@ControllerAdvice`).
- There are **no HTTP status codes** for business errors. The client checks the `errors` array.
- A response can contain **partial data *and* errors at the same time**, because each field succeeds or fails on its own.

---

## Step 7: Wrap-up / recap, about 5 min

Map each piece back to what they already know:

| Spring MVC | Spring GraphQL |
|---|---|
| `@RestController` | `@Controller` |
| `@RequestMapping("/books")` | (nothing: one `/graphql` endpoint) |
| `@GetMapping` | `@QueryMapping` |
| `@PostMapping` / `@PutMapping` / `@DeleteMapping` | `@MutationMapping` |
| `@PathVariable` / `@RequestParam` / `@RequestBody` | `@Argument` |
| Request/response DTOs | `input` / `type` in the schema |
| *(no equivalent)* | `@SchemaMapping` (field resolver) |
| `@ExceptionHandler` | `@GraphQlExceptionHandler` |
| `ResponseEntity` + status codes | Always 200 + `errors` array |
| Postman | GraphiQL |
| Entities, DAOs, services | **Unchanged** |

**Trade-offs to mention, so it doesn't sound like GraphQL is strictly better:**
- HTTP caching is harder (everything is a `POST` to one URL).
- Clients can write very expensive nested queries, so servers need depth/complexity limits.
- More moving parts for simple CRUD apps. REST is simpler and is still the most common choice.

## Optional exercises for students

1. Add a `getAllAuthors: [Author]` query.
2. Add a `books: [Book]` field to `type Author`, plus a `@SchemaMapping` resolver that uses `bookDAO.findByAuthor(author)` (that DAO method already exists). Then query authors → books → author… and talk about why nesting depth limits exist.
3. Add a `deleteBook(bookId: ID!): Boolean` mutation.
