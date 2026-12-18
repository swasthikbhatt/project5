package com.example.project5.repository;

import com.example.project5.model.Student;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public class StudentRepository
{
    /* What actually happens at startup
       Spring Boot reads application.properties for the database URL, username and password.
       Spring creates a DataSource, the connection pool to PostgreSQL.
       Spring creates the EntityManagerFactory. Hibernate reads your @Entity and @Embeddable classes, builds the mapping metadata, and prepares to create sessions. This happens once.
       Spring creates the StudentRepository object.
       Spring processes @PersistenceContext on the field. A built-in post-processor sees the annotation and sets the field to a shared EntityManager proxy, which is bound to the EntityManagerFactory. No real EntityManager exists yet.

       What happens later, when a request arrives
       A @Transactional method starts a transaction.
       Spring calls emf.createEntityManager() and binds the real EntityManager to that transaction.
       Your code calls entityManager.persist(student). The proxy looks up the real EntityManager for the current transaction and forwards the call to it.
       When the transaction ends, Spring closes that real EntityManager.*/
    // Yes, dependency injection is happening here, but @PersistenceContext is a special kind of injection: Spring injects a JPA-specific object, not an ordinary bean.
    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public void save(Student student)
    {
        entityManager.persist(student);
    }

    @Transactional(readOnly = true)
    public Student findById(Long id)
    {
        return entityManager.find(Student.class, id);
    }

    @Transactional(readOnly = true)
    public List<Student> findAll()
    {
        return entityManager.createQuery("SELECT s FROM Student s", Student.class).getResultList();
    }

    @Transactional
    public Student merge(Student student)
    {
        return entityManager.merge(student);
    }

    @Transactional
    public void remove(Student student)
    {
        entityManager.remove(student);
    }
}