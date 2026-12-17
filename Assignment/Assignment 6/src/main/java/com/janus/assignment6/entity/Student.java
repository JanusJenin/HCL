package com.janus.assignment6.entity;
import jakarta.persistence.*;
@Entity
@Table(name = "students", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80) private String name;
    @Column(nullable = false, unique = true, length = 120) private String email;
    @Column(nullable = false, length = 60) private String department;
    @Column(nullable = false) private Integer age;
    @Column(nullable = false, length = 15) private String phoneNumber;
    public Student() {}
    public Student(String name, String email, String department, Integer age, String phoneNumber) {
        this.name=name; this.email=email; this.department=department; this.age=age; this.phoneNumber=phoneNumber;
    }
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
    public String getDepartment(){return department;} public void setDepartment(String department){this.department=department;}
    public Integer getAge(){return age;} public void setAge(Integer age){this.age=age;}
    public String getPhoneNumber(){return phoneNumber;} public void setPhoneNumber(String phoneNumber){this.phoneNumber=phoneNumber;}
}