# GraphQL Demo — Spring Boot

A hands-on demonstration of building a **GraphQL API** with **Spring Boot**, covering queries, mutations, schema definition, and the layered architecture pattern.

---

## Table of Contents

1. [What is GraphQL?](#what-is-graphql)
2. [GraphQL vs REST](#graphql-vs-rest)
3. [Core GraphQL Concepts](#core-graphql-concepts)
4. [Project Overview](#project-overview)
5. [Project Structure](#project-structure)
6. [Key Code Walkthrough](#key-code-walkthrough)
   - [Schema Definition](#1-schema-definition)
   - [Models](#2-models)
   - [DTO — UserInput](#3-dto--userinput)
   - [Repository](#4-repository)
   - [Service](#5-service)
   - [Controller](#6-controller)
7. [How Data Flows](#how-data-flows)
8. [Running the Project](#running-the-project)
9. [Testing with GraphiQL](#testing-with-graphiql)

---

## What is GraphQL?

**GraphQL** is a query language for APIs, developed by Meta (Facebook). Unlike REST, where the server decides what data is returned, with GraphQL **the client specifies exactly what data it needs**.

Key properties:
- **Single endpoint** — all requests go to `/graphql`.
- **Strongly typed** — every piece of data is described by a schema.
- **No over-fetching / under-fetching** — clients get exactly what they asked for.

---

## GraphQL vs REST

| Feature | REST | GraphQL |
|---|---|---|
| Endpoints | Multiple (`/users`, `/posts`) | Single (`/graphql`) |
| Data shape | Fixed by server | Chosen by client |
| Over-fetching | Common | Eliminated |
| Under-fetching | Requires extra requests | Handled in one query |
| Type system | Informal (OpenAPI optional) | Built-in, enforced |

---

## Core GraphQL Concepts

| Concept | Description |
|---|---|
| **Schema** | The contract that defines all available types and operations |
| **Type** | A named object with fields (like a Java class) |
| **Query** | A read operation — equivalent to HTTP `GET` |
| **Mutation** | A write operation — equivalent to HTTP `POST/PUT/DELETE` |
| **Resolver** | The Java method that fulfils a Query or Mutation |
| **Argument** | A parameter passed into a Query or Mutation |
| **Input type** | A special type used only as an argument to Mutations |

---

## Project Overview

This project implements a simple **User management API** with GraphQL:

- **Fetch** a single user by ID
- **Fetch** all users
- **Create** a new user

Data is stored in an **in-memory `HashMap`** (no database required), making the project self-contained and easy to run.

**Tech stack:**
- Java 21
- Spring Boot 4.0.6
- `spring-boot-starter-graphql` (backed by Spring MVC / HTTP)

---

## Project Structure

```
graphqldemo/
├── pom.xml
└── src/main/
    ├── java/com/example/graphqldemo/
    │   ├── GraphqldemoApplication.java   ← Spring Boot entry point
    │   ├── controller/
    │   │   └── UserController.java       ← GraphQL resolvers
    │   ├── dto/
    │   │   └── UserInput.java            ← Mutation input object
    │   ├── model/
    │   │   ├── User.java                 ← User domain model
    │   │   └── Post.java                 ← Post domain model
    │   ├── repository/
    │   │   └── UserRepository.java       ← In-memory data store
    │   └── service/
    │       └── UserService.java          ← Business logic
    └── resources/
        ├── application.properties
        └── graphql/
            └── schema.graphqls           ← GraphQL schema
```

---

## Key Code Walkthrough

### 1. Schema Definition

**File:** `src/main/resources/graphql/schema.graphqls`

```graphql
type Query {
    getUser(id: ID): User
    getAllUsers: [User]
}

type Mutation {
    createUser(input: UserInput): User
}

type User {
    id: ID
    name: String
    email: String
    posts: [Post]
}

type Post {
    id: ID
    title: String
}

input UserInput {
    name: String
    email: String
}
```

**Key points:**
- `type Query` declares all **read** operations available to clients.
- `type Mutation` declares all **write** operations.
- `type User` and `type Post` are **output types** — they define what the server can return.
- `input UserInput` is an **input type** — it describes what the client must send when creating a user. Input types are a GraphQL best practice; they are separate from output types to keep the schema clean.
- `[User]` means a **list** of `User` objects.

---

### 2. Models

**File:** `src/main/java/com/example/graphqldemo/model/User.java`

```java
public class User {
    private String id;
    private String name;
    private String email;
    private List<Post> posts;

    // getters and setters ...
}
```

**File:** `src/main/java/com/example/graphqldemo/model/Post.java`

```java
public class Post {
    private String id;
    private String title;

    // getters and setters ...
}
```

The Java models **mirror the GraphQL schema types**. Spring for GraphQL automatically maps field names between the schema and the Java objects using their getters. Notice that `User` holds a `List<Post>` — matching the `posts: [Post]` field in the schema.

---

### 3. DTO — UserInput

**File:** `src/main/java/com/example/graphqldemo/dto/UserInput.java`

```java
public class UserInput {
    private String name;
    private String email;

    // getters and setters ...
}
```

This class corresponds to the `input UserInput` type in the schema. It is a **Data Transfer Object (DTO)** — a plain container for data coming *in* from the client. Keeping it separate from the `User` model is good practice, as the model may have fields (like `id` or `posts`) that the client should not set directly.

---

### 4. Repository

**File:** `src/main/java/com/example/graphqldemo/repository/UserRepository.java`

```java
@Repository
public class UserRepository {

    private final Map<String, User> db = new HashMap<>();

    public User save(User user) {
        db.put(user.getId(), user);
        return user;
    }

    public User findById(String id) {
        return db.get(id);
    }

    public List<User> findAll() {
        return new ArrayList<>(db.values());
    }
}
```

The repository is responsible for **data access**. Here the "database" is just a `HashMap` keyed by the user's `id`. In a real application, this layer would talk to a database (e.g., via Spring Data JPA). The `@Repository` annotation marks it as a Spring-managed bean.

---

### 5. Service

**File:** `src/main/java/com/example/graphqldemo/service/UserService.java`

```java
@Service
public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public User createUser(String name, String email) {
        User user = new User();
        user.setId(UUID.randomUUID().toString());   // auto-generate a unique ID
        user.setName(name);
        user.setEmail(email);
        return repository.save(user);
    }

    public User getUser(String id) {
        return repository.findById(id);
    }

    public List<User> getAllUsers() {
        return repository.findAll();
    }
}
```

The service layer contains the **business logic**. It generates a random `UUID` as the user's ID before delegating persistence to the repository. `@Service` marks this as a Spring bean.

---

### 6. Controller

**File:** `src/main/java/com/example/graphqldemo/controller/UserController.java`

```java
@Controller
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @QueryMapping                                   // maps to Query.getUser in schema
    public User getUser(@Argument String id) {
        return service.getUser(id);
    }

    @QueryMapping                                   // maps to Query.getAllUsers in schema
    public List<User> getAllUsers() {
        return service.getAllUsers();
    }

    @MutationMapping                                // maps to Mutation.createUser in schema
    public User createUser(@Argument UserInput input) {
        return service.createUser(input.getName(), input.getEmail());
    }
}
```

This is the **GraphQL resolver layer**. Spring for GraphQL wires schema operations to Java methods by convention:

| Annotation | Purpose |
|---|---|
| `@QueryMapping` | Marks a method as a resolver for a `Query` field. The method name must match the field name in the schema. |
| `@MutationMapping` | Marks a method as a resolver for a `Mutation` field. |
| `@Argument` | Binds a GraphQL argument to a Java method parameter. Spring automatically deserialises the incoming data into the Java type (e.g., `UserInput`). |

---

## How Data Flows

```
Client (GraphiQL / Postman / Frontend)
         │
         │  POST /graphql  { query / mutation + variables }
         ▼
   UserController   (@QueryMapping / @MutationMapping)
         │
         ▼
   UserService      (business logic, ID generation)
         │
         ▼
   UserRepository   (in-memory HashMap storage)
         │
         ▼
   User / [User]    (returned up the chain → serialised to JSON by Spring)
```

---

## Running the Project

**Prerequisites:** Java 21+, Maven

```bash
# Clone / navigate to the project
cd graphqldemo

# Run with Maven wrapper
./mvnw spring-boot:run          # Linux / macOS
mvnw.cmd spring-boot:run        # Windows
```

The server starts on **`http://localhost:8080`**.

---

## Testing with GraphiQL

`application.properties` enables the built-in GraphiQL browser UI:

```properties
spring.graphql.graphiql.enabled=true
```

Open **`http://localhost:8080/graphiql`** in your browser to get an interactive query editor.

**Example — create a user:**
```graphql
mutation {
  createUser(input: { name: "Alice", email: "alice@example.com" }) {
    id
    name
    email
  }
}
```

**Example — fetch all users:**
```graphql
query {
  getAllUsers {
    id
    name
    email
  }
}
```

**Example — fetch a single user by ID:**
```graphql
query {
  getUser(id: "paste-uuid-here") {
    id
    name
    email
  }
}
```
