# 𝐩𝐫𝐨𝐣𝐞𝐜𝐭𝟓

# Spring Data JPA vs Plain JPA with EntityManager

## 1. Spring Data JPA

A Spring library that writes the repository for you. You declare an interface, and Spring generates the implementation at startup using JpaRepository (the "magic" interfaces).

```java
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {}
```

Ready to use with no code written:

```java
repo.save(student);        // persist or merge
repo.findById(1L);         // find
repo.findAll();            // select all
repo.deleteById(1L);       // remove
```

Custom queries can be written as method names (`findByEmail`) or with `@Query`.

## 2. Plain JPA with EntityManager

You write the repository class yourself and call the JPA API directly.

```java
@Repository
public class StudentRepository 
{
    @PersistenceContext
    private EntityManager entityManager;

    public void save(Student student) 
    {
        entityManager.persist(student);
    }

    public Student findById(Long id) 
    {
        return entityManager.find(Student.class, id);
    }
}
```

## 3. Layer Architecture

```
┌──────────────────────────────────────────────────────────────┐
│  YOUR CODE                                                   │
│  Entity classes (@Entity, @Embeddable)                       │
│  Service / Controller                                        │
└───────────────┬──────────────────────────────┬───────────────┘
                │ option A                     │ option B
                ▼                              ▼
┌───────────────────────────────┐   ┌──────────────────────────┐
│ SPRING DATA JPA (optional)    │   │ Your own repository      │
│ interface extends             │   │ that injects             │
│ JpaRepository                 │   │ EntityManager            │
│ Spring generates the code     │   │ (project5 does this)     │
└───────────────┬───────────────┘   └────────────┬─────────────┘
                │                                │
                └────────────────┬───────────────┘
                                 ▼
┌──────────────────────────────────────────────────────────────┐
│  JPA (jakarta.persistence)  ← the SPECIFICATION              │
│  Interfaces and annotations: EntityManager, @Entity, @Id,    │
│  @OneToMany, @Embeddable ...                                 │
└───────────────────────────────┬──────────────────────────────┘
                                ▼
┌──────────────────────────────────────────────────────────────┐
│  HIBERNATE  ← the IMPLEMENTATION of JPA                      │
│  Turns objects into SQL, tracks changes, manages cache       │
└───────────────────────────────┬──────────────────────────────┘
                                ▼
┌──────────────────────────────────────────────────────────────┐
│  JDBC  ← Java's standard database API (the driver layer)     │
│  Sends SQL over the network through the PostgreSQL driver    │
└───────────────────────────────┬──────────────────────────────┘
                                ▼
┌──────────────────────────────────────────────────────────────┐
│  POSTGRESQL  ← the database that stores the rows             │
└──────────────────────────────────────────────────────────────┘
```

## 4. Comparison

| Aspect | Spring Data JPA | Plain JPA (EntityManager) |
|---|---|---|
| Who writes the repository | Spring generates it | You write it |
| Interface needed | Yes (`extends JpaRepository`) | No, a class is fine |
| Basic CRUD | Free | You code each method |
| Custom queries | Method names or `@Query` | JPQL or Criteria API by hand |
| Transactions | Built into generated methods | You add `@Transactional` |
| Code amount | Very little | More, with full control |

## 5. What Project 5 Actually Uses

Your `pom.xml` includes `spring-boot-starter-data-jpa`. That dependency brings in JPA, Hibernate and the Spring Data JPA library, so the Spring Data JPA classes are on the classpath.

However, `StudentRepository` is a normal `@Repository` class that uses `EntityManager`, not an interface extending `JpaRepository`.

> **In short:** you have the Spring Data JPA dependency, but you write the repository the plain JPA way.

Switching to Spring Data JPA means changing the class into an interface that extends `JpaRepository` and removing the manual methods. The service and controller code can stay the same.

## 6. Key Takeaways

- **JPA** is the specification (rules and annotations).
- **Hibernate** is the implementation of JPA.
- **Spring Data JPA** is an optional layer that generates repositories.
- **Project 5** uses JPA and Hibernate directly through `EntityManager`.