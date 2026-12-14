
package lk.ousl.api.demo;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Map;


// 1. MAIN APPLICATION

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}


// 2. STUDENT ENTITY

@Entity
@Table(name = "students")
class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String registrationNumber;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String course;

    public Student() {
    }

    public Long getId() {
        return id;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }
}


// 3. STUDENT REPOSITORY

interface StudentRepository
        extends JpaRepository<Student, Long> {

    boolean existsByRegistrationNumber(String registrationNumber);

    boolean existsByRegistrationNumberAndIdNot(
            String registrationNumber, Long id);
}


// 4. REST CONTROLLER

@RestController
@RequestMapping("/api/students")
class StudentController {

    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }


    // CREATE STUDENT

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student createStudent(@RequestBody Student student) {

        validateStudent(student);

        if (repository.existsByRegistrationNumber(
                student.getRegistrationNumber())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Registration number already exists");
        }

        Student newStudent = new Student();

        copyDetails(student, newStudent);

        return repository.save(newStudent);
    }


    // READ ALL STUDENTS

    @GetMapping
    public List<Student> getAllStudents() {

        return repository.findAll();
    }


    // READ STUDENT BY ID

    @GetMapping("/{id}")
    public Student getStudent(@PathVariable Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"));
    }


    // UPDATE STUDENT

    @PutMapping("/{id}")
    public Student updateStudent(
            @PathVariable Long id,
            @RequestBody Student student) {

        Student existing = getStudent(id);

        validateStudent(student);

        if (repository.existsByRegistrationNumberAndIdNot(
                student.getRegistrationNumber(), id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Registration number already exists");
        }

        copyDetails(student, existing);

        return repository.save(existing);
    }


    // DELETE STUDENT

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable Long id) {

        Student student = getStudent(id);

        repository.delete(student);
    }


    // INPUT VALIDATION

    private void validateStudent(Student student) {

        if (isEmpty(student.getRegistrationNumber())
                || isEmpty(student.getName())
                || isEmpty(student.getEmail())
                || isEmpty(student.getCourse())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "All fields are required");
        }

        if (!student.getEmail().matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid email address");
        }
    }

    private boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }


    // COPY STUDENT DETAILS

    private void copyDetails(Student source, Student target) {

        target.setRegistrationNumber(
                source.getRegistrationNumber());

        target.setName(source.getName());
        target.setEmail(source.getEmail());
        target.setCourse(source.getCourse());
    }
}


// 5. APPLICATION INFORMATION

@RestController
class HomeController {

    @GetMapping("/api/info")
    public Map<String, String> info() {

        return Map.of(
                "application", "OUSL Student Management",
                "version", "1.0.0",
                "status", "RUNNING",
                "students", "/api/students",
                "health", "/actuator/health"
        );
    }
}


// 6. ERROR HANDLING

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleError(
            ResponseStatusException exception) {

        return ResponseEntity
                .status(exception.getStatusCode())
                .body(Map.of(
                        "status", exception.getStatusCode().value(),
                        "message", exception.getReason()
                ));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDatabaseError() {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of(
                        "status", 409,
                        "message", "Database constraint violation"
                ));
    }
}
