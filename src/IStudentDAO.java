import java.util.List;
public interface IStudentDAO {
    List<Student> getAllStudents();
    boolean addStudent(Student student);
    void updateStudent(Student student);
    void deleteStudent(int studentId);
}