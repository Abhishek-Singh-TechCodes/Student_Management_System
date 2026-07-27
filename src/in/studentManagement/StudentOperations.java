import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;

public class StudentOperations {

    Scanner sc = new Scanner(System.in);
    
    

    // Add Student
    
    public void addStudent() {

        try {

            Connection con = DBConnection.getConnection();

            System.out.print("Enter Student ID : ");
            int id = sc.nextInt();
            sc.nextLine();

            String checkQuery =
                    "SELECT * FROM students WHERE id=?";

            PreparedStatement check =
                    con.prepareStatement(checkQuery);

            check.setInt(1, id);

            ResultSet rs = check.executeQuery();

            if(rs.next()) {
                System.out.println("ID Already Exists");
                return;
            }

            System.out.print("Enter Name : ");
            String name = sc.nextLine();

            System.out.print("Enter Age : ");
            int age = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter Course : ");
            String course = sc.nextLine();

            String query =
                    "INSERT INTO students VALUES(?,?,?,?)";

            PreparedStatement ps =
                    con.prepareStatement(query);

            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setInt(3, age);
            ps.setString(4, course);

            ps.executeUpdate();

            System.out.println("Student Added Successfully");

        } catch(Exception e) {
            System.out.println(e);
        }
    }
    
    
    
    
    

    // View Students
    
    public void viewStudents() {

        try {

            Connection con = DBConnection.getConnection();

            String query = "SELECT * FROM students";

            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(query);

            System.out.println("\n===== STUDENT LIST =====");

            while(rs.next()) {

                System.out.println("----------------------");
                System.out.println("ID      : " + rs.getInt("id"));
                System.out.println("Name    : " + rs.getString("name"));
                System.out.println("Age     : " + rs.getInt("age"));
                System.out.println("Course  : " + rs.getString("course"));
            }

        } catch(Exception e) {
            System.out.println(e);
        }
    }

    
    
    
    
    
    // Search Student
    
    public void searchStudent() {

        try {

            Connection con = DBConnection.getConnection();

            System.out.print("Enter Student ID : ");
            int id = sc.nextInt();

            String query =
                    "SELECT * FROM students WHERE id=?";

            PreparedStatement ps =
                    con.prepareStatement(query);

            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            if(rs.next()) {

                System.out.println("\nStudent Found");
                System.out.println("----------------------");
                System.out.println("ID      : " + rs.getInt("id"));
                System.out.println("Name    : " + rs.getString("name"));
                System.out.println("Age     : " + rs.getInt("age"));
                System.out.println("Course  : " + rs.getString("course"));

            } else {
                System.out.println("Student Not Found");
            }

        } catch(Exception e) {
            System.out.println(e);
        }
    }
    
    
    
    
    

    // Update Student
    
    public void updateStudent() {

        try {

            Connection con = DBConnection.getConnection();

            System.out.print("Enter Student ID : ");
            int id = sc.nextInt();
            sc.nextLine();

            System.out.print("New Name : ");
            String name = sc.nextLine();

            System.out.print("New Age : ");
            int age = sc.nextInt();
            sc.nextLine();

            System.out.print("New Course : ");
            String course = sc.nextLine();

            String query =
            "UPDATE students SET name=?, age=?, course=? WHERE id=?";

            PreparedStatement ps =
                    con.prepareStatement(query);

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, course);
            ps.setInt(4, id);

            int row = ps.executeUpdate();

            if(row > 0) {
                System.out.println("Student Updated");
            } else {
                System.out.println("Student Not Found");
            }

        } catch(Exception e) {
            System.out.println(e);
        }
    }
    
    
    
    
    

    // Delete Student
    
    public void deleteStudent() {

        try {

            Connection con = DBConnection.getConnection();

            System.out.print("Enter Student ID : ");
            int id = sc.nextInt();

            String query =
                    "DELETE FROM students WHERE id=?";

            PreparedStatement ps =
                    con.prepareStatement(query);

            ps.setInt(1, id);

            int row = ps.executeUpdate();

            if(row > 0) {
                System.out.println("Student Deleted");
            } else {
                System.out.println("Student Not Found");
            }

        } catch(Exception e) {
            System.out.println(e);
        }
    }
}
