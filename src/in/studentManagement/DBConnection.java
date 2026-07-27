import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

	 private static Connection con;

	    public static Connection getConnection() {

	        try {

	        	con=DriverManager.getConnection("jdbc:mysql://localhost:3306/studentdb","root","Root@123");

	        } catch (Exception e) {
	            System.out.println("Database Connection Error");
	            System.out.println(e);
	        }

	        return con;
	    }

}
