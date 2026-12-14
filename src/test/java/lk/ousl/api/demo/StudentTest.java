package lk.ousl.api.demo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StudentTest {

    @Test
    void testStudentDetails() {
        Student student = new Student();

        student.setRegistrationNumber("S001");
        student.setName("Kamal Perera");
        student.setEmail("kamal@example.com");
        student.setCourse("Cloud Computing");

        assertEquals("S001", student.getRegistrationNumber());
        assertEquals("Kamal Perera", student.getName());
        assertEquals("kamal@example.com", student.getEmail());
        assertEquals("Cloud Computing", student.getCourse());
    }
}