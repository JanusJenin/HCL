package com.janus.assignment8;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
class GradeConfig {
    @Bean StudentRepository studentRepository() { return new InMemoryStudentRepository(); }
    @Bean GradeService gradeService(StudentRepository repository) { return new GradeService(repository); }
}