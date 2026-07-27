import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Login login = new Login();

        if(!login.loginUser()) {
            return;
        }

        StudentOperations student = new StudentOperations();

        Scanner sc = new Scanner(System.in);

        int choice;

        do {

            System.out.println("\n==============================");
            System.out.println(" STUDENT MANAGEMENT SYSTEM");
            System.out.println("==============================");
            System.out.println("1. Add Student");
            System.out.println("2. View Students");
            System.out.println("3. Search Student");
            System.out.println("4. Update Student");
            System.out.println("5. Delete Student");
            System.out.println("6. Exit");
            System.out.print("Enter Choice : ");

            choice = sc.nextInt();

            switch(choice) {

                case 1:
                    student.addStudent();
                    break;

                case 2:
                    student.viewStudents();
                    break;

                case 3:
                    student.searchStudent();
                    break;

                case 4:
                    student.updateStudent();
                    break;

                case 5:
                    student.deleteStudent();
                    break;

                case 6:
                    System.out.println("Thank You");
                    break;

                default:
                    System.out.println("Invalid Choice");
            }

        } while(choice != 6);

        sc.close();
    }
}