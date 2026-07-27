import java.util.Scanner;

public class Login {
	 Scanner sc = new Scanner(System.in);

	    public boolean loginUser() {

	        String username = "admin";
	        String password = "1234";

	        System.out.println("\n=================================");
	        System.out.println(" STUDENT MANAGEMENT SYSTEM");
	        System.out.println("=================================");

	        System.out.print("Username : ");
	        String user = sc.nextLine();

	        System.out.print("Password : ");
	        String pass = sc.nextLine();

	        if(user.equals(username) && pass.equals(password)) {

	            System.out.println("\nLogin Successful");
	            return true;
	        }

	        System.out.println("\nInvalid Username or Password");
	        return false;
	    }

	}
