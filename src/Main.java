import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import dao.ClaimDAO;
import dao.PolicyDAO;
import dao.UserDAO;
import model.Claim;
import model.Policy;
import model.User;
import service.ClaimService;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    private static final UserDAO userDAO = new UserDAO();
    private static final PolicyDAO policyDAO = new PolicyDAO();
    private static final ClaimDAO claimDAO = new ClaimDAO();
    private static final ClaimService claimService = new ClaimService();

    private static User loggedInUser = null;

    public static void main(String[] args) throws Exception {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        
        server.createContext("/", new HomeHandler());
        server.createContext("/login", new LoginHandler());
        server.createContext("/register", new RegisterHandler());
        server.createContext("/dashboard", new DashboardHandler());
        server.createContext("/submit-claim", new SubmitClaimHandler());
        server.createContext("/logout", new LogoutHandler());

        server.setExecutor(null);
        System.out.println("Web Server Started! Visit: http://localhost:" + port);
        server.start();
    }

    private static String getHead(String title) {
        return "<!DOCTYPE html><html><head><title>" + title + "</title>"
             + "<style>"
             + "body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: #f0f2f5; margin: 0; padding: 20px; color: #333; }"
             + ".container { max-width: 800px; margin: 0 auto; background: white; padding: 30px; border-radius: 8px; box-shadow: 0 4px 6px rgba(0,0,0,0.1); }"
             + "h1, h2 { color: #1a73e8; }"
             + ".btn { background: #1a73e8; color: white; padding: 10px 15px; border: none; border-radius: 4px; cursor: pointer; font-size: 16px; text-decoration: none; display: inline-block; }"
             + ".btn:hover { background: #1557b0; }"
             + "input, select { width: 100%; padding: 10px; margin: 10px 0; border: 1px solid #ccc; border-radius: 4px; box-sizing: border-box; }"
             + "table { width: 100%; border-collapse: collapse; margin-top: 15px; }"
             + "th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }"
             + "th { background-color: #f8f9fa; }"
             + ".card { background: #fafafa; border: 1px solid #eee; padding: 15px; margin-top: 20px; border-radius: 5px; }"
             + ".badge { padding: 5px 10px; border-radius: 12px; font-size: 12px; font-weight: bold; background: #ffc107; color: #000; }"
             + "</style></head><body><div class='container'>";
    }
    private static String getFooter() {
        return "</div></body></html>";
    }

    static class HomeHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (loggedInUser != null) {
                redirect(exchange, "/dashboard");
                return;
            }
            String html = getHead("Welcome to Claim Tracker")
                    + "<div style='text-align: center;'>"
                    + "<h1>Health Insurance Claim Tracker</h1>"
                    + "<p>Welcome! Please login or register to manage your claims.</p>"
                    + "<div style='display: flex; justify-content: space-around; margin-top: 30px;'>"
                    + "<div class='card' style='width: 45%;'>"
                    + "<h2>Login</h2>"
                    + "<form action='/login' method='POST'>"
                    + "<input type='email' name='email' placeholder='Email' required>"
                    + "<input type='password' name='password' placeholder='Password' required>"
                    + "<button type='submit' class='btn'>Login</button>"
                    + "</form></div>"
                    + "<div class='card' style='width: 45%;'>"
                    + "<h2>Register</h2>"
                    + "<form action='/register' method='POST'>"
                    + "<input type='text' name='name' placeholder='Full Name' required>"
                    + "<input type='email' name='email' placeholder='Email' required>"
                    + "<input type='password' name='password' placeholder='Password' required>"
                    + "<button type='submit' class='btn'>Register</button>"
                    + "</form></div>"
                    + "</div></div>"
                    + getFooter();
            sendHtml(exchange, html);
        }
    }

    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> formData = parseFormData(exchange.getRequestBody());
                User user = userDAO.loginUser(formData.get("email"), formData.get("password"));
                if (user != null) {
                    loggedInUser = user;
                    redirect(exchange, "/dashboard");
                } else {
                    sendHtml(exchange, getHead("Error") + "<h2 style='color:red;'>Invalid login!</h2><a href='/'>Go Back</a>" + getFooter());
                }
            } else { redirect(exchange, "/"); }
        }
    }

    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
             if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> formData = parseFormData(exchange.getRequestBody());
                User newUser = new User(0, formData.get("name"), formData.get("email"), formData.get("password"), "POLICYHOLDER");
                if (userDAO.registerUser(newUser)) {
                    sendHtml(exchange, getHead("Success") + "<h2>Registration Successful!</h2><a href='/'>Click here to login</a>" + getFooter());
                } else {
                    sendHtml(exchange, getHead("Error") + "<h2 style='color:red;'>Registration failed. Email might exist.</h2><a href='/'>Go Back</a>" + getFooter());
                }
             } else { redirect(exchange, "/"); }
        }
    }

    static class DashboardHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (loggedInUser == null) {
                redirect(exchange, "/");
                return;
            }

            StringBuilder html = new StringBuilder();
            html.append(getHead("Dashboard"));
            html.append("<div style='display:flex; justify-content:space-between; align-items:center;'>");
            html.append("<h1>Welcome, ").append(loggedInUser.getName()).append("</h1>");
            html.append("<a href='/logout' style='color:#dc3545; text-decoration:none;'>Logout</a>");
            html.append("</div>");

            List<Policy> policies = policyDAO.getPoliciesByUserId(loggedInUser.getUserId());
            html.append("<h2>My Policies</h2>");
            if (policies.isEmpty()) {
                html.append("<p>No active policies.</p>");
            } else {
                html.append("<table><tr><th>ID</th><th>Plan Name</th><th>Coverage Amt</th><th>Premium</th></tr>");
                for (Policy p : policies) {
                    html.append("<tr><td>").append(p.getPolicyId()).append("</td>")
                        .append("<td>").append(p.getPolicyName()).append("</td>")
                        .append("<td>$").append(p.getCoverageAmount()).append("</td>")
                        .append("<td>$").append(p.getPremiumAmount()).append("</td></tr>");
                }
                html.append("</table>");
            }

            html.append("<div class='card'><h2>Submit a new Claim</h2>");
            if (policies.isEmpty()) {
                html.append("<p>You must have an active policy to submit a claim.</p></div>");
            } else {
                html.append("<form action='/submit-claim' method='POST'>");
                html.append("<label>Select Policy:</label>");
                html.append("<select name='policyId'>");
                for(Policy p : policies) {
                    html.append("<option value='").append(p.getPolicyId()).append("'>").append(p.getPolicyName()).append("</option>");
                }
                html.append("</select>");
                html.append("<input type='number' step='0.01' name='amount' placeholder='Claim Amount ($)' required>");
                html.append("<button type='submit' class='btn'>Submit Claim Request</button>");
                html.append("</form></div>");
            }

            List<Claim> claims = claimDAO.getClaimsByUserId(loggedInUser.getUserId());
            html.append("<h2>My Tracking History</h2>");
            if (claims.isEmpty()) {
                html.append("<p>No claims submitted yet.</p>");
            } else {
                html.append("<table><tr><th>Claim ID</th><th>Policy Ref</th><th>Amount</th><th>Date</th><th>Status</th></tr>");
                for (Claim c : claims) {
                    html.append("<tr><td>#").append(c.getClaimId()).append("</td>")
                        .append("<td>P-").append(c.getPolicyId()).append("</td>")
                        .append("<td>$").append(c.getAmount()).append("</td>")
                        .append("<td>").append(c.getClaimDate()).append("</td>")
                        .append("<td><span class='badge'>").append(c.getStatus()).append("</span></td></tr>");
                }
                html.append("</table>");
            }

            html.append(getFooter());
            sendHtml(exchange, html.toString());
        }
    }

    static class SubmitClaimHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (loggedInUser == null) { redirect(exchange, "/"); return; }
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> formData = parseFormData(exchange.getRequestBody());
                try {
                    int policyId = Integer.parseInt(formData.get("policyId"));
                    double amount = Double.parseDouble(formData.get("amount"));
                    
                    Claim newClaim = new Claim(0, loggedInUser.getUserId(), policyId, amount, new Date(System.currentTimeMillis()), "Pending");
                    boolean success = claimService.processNewClaim(newClaim);
                    
                    if (success) {
                        redirect(exchange, "/dashboard");
                    } else {
                        sendHtml(exchange, getHead("Error") + "<h2 style='color:red;'>Claim failed. You might have exceeded bounds.</h2><a href='/dashboard'>Go Back</a>" + getFooter());
                    }
                } catch (Exception e) {
                    sendHtml(exchange, getHead("Error") + "<h2 style='color:red;'>Form Error</h2><a href='/dashboard'>Go Back</a>" + getFooter());
                }
            }
        }
    }

    static class LogoutHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            loggedInUser = null;
            redirect(exchange, "/");
        }
    }

    private static void sendHtml(HttpExchange exchange, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void redirect(HttpExchange exchange, String path) throws IOException {
        exchange.getResponseHeaders().set("Location", path);
        exchange.sendResponseHeaders(302, -1);
    }

    private static Map<String, String> parseFormData(InputStream is) throws IOException {
        byte[] raw = new byte[is.available()];
        is.read(raw);
        String body = new String(raw, StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        String[] pairs = body.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2) {
                map.put(URLDecoder.decode(keyValue[0], "UTF-8"), URLDecoder.decode(keyValue[1], "UTF-8"));
            }
        }
        return map;
    }
}
