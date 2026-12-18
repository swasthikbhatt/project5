package com.example.project5.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "students_info")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@ToString
@EqualsAndHashCode
public class Student
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long id;

    @Column(name = "student_name", nullable = false, length = 100)
    private String name;

    @Column(name = "student_email", unique = true, nullable = false, length = 150, insertable = true, updatable = true)
    private String email;

    @Column(name = "student_age")
    private int age;
}