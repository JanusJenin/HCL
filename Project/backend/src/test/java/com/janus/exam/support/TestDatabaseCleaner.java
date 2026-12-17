package com.janus.exam.support;

import com.janus.exam.attempt.repository.AttemptRepository;
import com.janus.exam.question.repository.QuestionRepository;
import com.janus.exam.question.repository.TagRepository;
import com.janus.exam.result.repository.ResultRepository;
import com.janus.exam.test.repository.TestAssignmentRepository;
import com.janus.exam.test.repository.TestRepository;
import com.janus.exam.user.repository.AppUserRepository;
import com.janus.exam.user.repository.BatchRepository;
import com.janus.exam.user.repository.FacultyRepository;
import com.janus.exam.user.repository.StudentRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Test-only database cleaner that deletes rows in foreign-key-safe order between test runs.
 */
@Component
public class TestDatabaseCleaner {

    private final ResultRepository resultRepository;
    private final AttemptRepository attemptRepository;
    private final TestAssignmentRepository assignmentRepository;
    private final TestRepository testRepository;
    private final QuestionRepository questionRepository;
    private final TagRepository tagRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final AppUserRepository userRepository;
    private final BatchRepository batchRepository;

    public TestDatabaseCleaner(
            ResultRepository resultRepository,
            AttemptRepository attemptRepository,
            TestAssignmentRepository assignmentRepository,
            TestRepository testRepository,
            QuestionRepository questionRepository,
            TagRepository tagRepository,
            StudentRepository studentRepository,
            FacultyRepository facultyRepository,
            AppUserRepository userRepository,
            BatchRepository batchRepository
    ) {
        this.resultRepository = resultRepository;
        this.attemptRepository = attemptRepository;
        this.assignmentRepository = assignmentRepository;
        this.testRepository = testRepository;
        this.questionRepository = questionRepository;
        this.tagRepository = tagRepository;
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
        this.userRepository = userRepository;
        this.batchRepository = batchRepository;
    }

    @Transactional
    public void clearAll() {
        resultRepository.deleteAll();
        attemptRepository.deleteAll();
        assignmentRepository.deleteAll();
        testRepository.deleteAll();
        questionRepository.deleteAll();
        tagRepository.deleteAll();
        studentRepository.deleteAll();
        facultyRepository.deleteAll();
        userRepository.deleteAll();
        batchRepository.deleteAll();
    }
}
