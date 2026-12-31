package com.janus.assignment8;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GradeServiceTest {
    @ParameterizedTest
    @CsvSource({"0,FAIL","49,FAIL","50,PASS","74,PASS","75,DISTINCTION","100,DISTINCTION"})
    void calculatesBoundaryGrades(int marks, String expected) {
        assertEquals(expected, new GradeService(id -> java.util.Optional.empty()).grade(marks));
    }

    @Test void rejectsMarksOutsideRange() {
        GradeService service = new GradeService(id -> java.util.Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.grade(-1));
        assertThrows(IllegalArgumentException.class, () -> service.grade(101));
    }

    @Test void usesRepositoryToFindStudent() {
        StudentRepository repository = mock(StudentRepository.class);
        when(repository.findById(7)).thenReturn(java.util.Optional.of(new Student(7, "Test", 82)));
        GradeService service = new GradeService(repository);
        assertEquals("DISTINCTION", service.gradeForStudent(7));
        verify(repository).findById(7);
    }

    @Test void missingStudentThrowsException() {
        StudentRepository repository = mock(StudentRepository.class);
        when(repository.findById(99)).thenReturn(java.util.Optional.empty());
        assertThrows(StudentNotFoundException.class, () -> new GradeService(repository).gradeForStudent(99));
    }
}