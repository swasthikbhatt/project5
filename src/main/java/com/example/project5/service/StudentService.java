package com.example.project5.service;

import com.example.project5.model.Student;
import com.example.project5.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class StudentService
{
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository)
    {
        this.studentRepository = studentRepository;
    }

    /* persist() only accepts new entities, which have a null id.
       The risk comes from the request body. Spring binds the JSON directly into the Student entity, so a client could send:
       { "id": 5, "name": "Asha", "email": "asha@mail.com", "age": 21 }
       Without setId(null), persist() would throw detached entity passed to persist. With it, the id is cleared and the student is inserted as new. The client's id is ignored, which is what you want for create.*/
    @Transactional
    public Student create(Student student)
    {
        student.setId(null);                 // ensure it's treated as new
        studentRepository.save(student);     // persist; id is set after this
        return student;
    }

    @Transactional(readOnly = true)
    public Student getById(Long id)
    {
        Student student = studentRepository.findById(id);
        if (student == null)
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found: " + id);
        }
        return student;
    }

    @Transactional(readOnly = true)
    public List<Student> getAll()
    {
        return studentRepository.findAll();
    }

    /* The one-line idea
       When you load a student inside a transaction, Spring/Hibernate watches it. If you change it, the change is saved automatically. You don't have to call save or merge.
       Student s = studentRepository.findById(1L);   -->  load the student
       s.setAge(22);                                  --> change it
       that's it, the database is updated when the transaction ends, so no need of merge again.
       You don't need to understand the internals right now. Just remember that loading first makes saving automatic.

       When to use merge
       Only if you did not load the student first, for example when the student comes in as a brand new object from the request. Then merge says "copy this onto the saved one".

       Simple rule
       Loaded first, then changed: just change it. Done.
       Not loaded, came from the request: use merge.
     */
    @Transactional
    public Student update(Long id, Student incoming)
    {
        Student existing = getById(id);   // load it
        existing.setName(incoming.getName());   // change it
        existing.setAge(incoming.getAge());
        return existing;                  // saved automatically
    }

    /* What happens
       merge looks up the row with id = 1 in the database.
       It copies name, email and age from your incoming object onto that loaded row.
       It returns the managed copy, and the UPDATE is saved at commit.
       merge copies every field. If the JSON leaves out age, it becomes 0 and overwrites the stored value. That's why, in this project, loading the student first and changing only the fields you want is the safer choice.
     */
    @Transactional
    public Student updateFromRequest(Student incoming)
    {
        return studentRepository.merge(incoming);
    }

    @Transactional
    public void delete(Long id)
    {
        Student student = getById(id);       // 404 if missing
        studentRepository.remove(student);
    }
}