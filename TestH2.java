import dao.UserDAO;
import model.User;

public class TestH2 {
    public static void main(String[] args) {
        UserDAO dao = new UserDAO();
        System.out.println("Registering...");
        boolean success = dao.registerUser(new User(0, "Test", "test@example.com", "pass", "POLICYHOLDER"));
        System.out.println("Registered: " + success);

        System.out.println("Logging in...");
        User u = dao.loginUser("test@example.com", "pass");
        System.out.println("Login info: " + u);
    }
}
