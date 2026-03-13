package login;

import common.RedisUtil;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;
import jakarta.servlet.http.Cookie;

import org.jasypt.util.password.StrongPasswordEncryptor;

@WebServlet(name = "login.EmployeeLoginServlet", urlPatterns = "/_dashboard/api/login")
public class EmployeeLoginServlet extends HttpServlet {
    // Create a dataSource which registered in web.
    //@Resource(name = "jdbc/moviedb")
    private DataSource dataSource;
    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/slave");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    private static final int SESSION_TTL_SECONDS = 24 * 60 * 60;
    public void init() {
        RedisUtil.init();
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        PrintWriter out = response.getWriter();

        String gRecaptchaResponse = request.getParameter("g-recaptcha-response");
        if (gRecaptchaResponse == null ||
                gRecaptchaResponse.isEmpty()) {
            JsonObject jsonObject = new JsonObject();

            jsonObject.addProperty("status", "error");
            jsonObject.addProperty("message", "Please complete reCAPTCHA");response.getWriter().write(jsonObject.toString());
            out.write(jsonObject.toString());

            return;
        }

        System.out.println("gRecaptchaResponse=" + gRecaptchaResponse);

        // Verify reCAPTCHA
        try {
            RecaptchaVerifyUtils.verify(gRecaptchaResponse);
        } catch (Exception e) {
            e.printStackTrace();
            JsonObject jsonObject = new JsonObject();

            jsonObject.addProperty("status", "error");
            jsonObject.addProperty("message", "reCAPTCHA error");
            request.getServletContext().log("reCAPTCHA error", e);
            //response.getWriter().write(jsonObject.toString());
            out.write(jsonObject.toString());

            return;
        }
        //out.close();

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        JsonObject responseJsonObject = new JsonObject();
        try (Connection conn = dataSource.getConnection()) {

            String email = request.getParameter("email");
            String password = request.getParameter("password");
            // Declare our statement


            String query = "SELECT email, password FROM employees WHERE email = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            // Set the parameter represented by "?" in the query to the id we get from url,
            // num 1 indicates the first "?" in the query
            statement.setString(1, email);
            ResultSet rs = statement.executeQuery();

            //boolean validInfo = false;

            boolean success = false;
            if (rs.next()) {
                String dbPassword = rs.getString("password");

                success = new StrongPasswordEncryptor().checkPassword(password, dbPassword);
                if (success){
                    // Login success:
                    String employeeEmail = rs.getString("email");
                    request.getSession().setAttribute("employeeEmail", employeeEmail);
                    request.getServletContext().log("Employee Email in session: " + employeeEmail);
                    // set this user into the session
                    request.getSession().setAttribute("role", "employee");
                    request.getSession().setAttribute("user", new User(email));

                    responseJsonObject.addProperty("status", "success");
                    responseJsonObject.addProperty("message", "success");

                    DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
                    String loginTime = dateFormat.format(new Date());
                    String sessionId = UUID.randomUUID().toString();
                    // Serialize login session data as JSON for Redis set/get usage.
                    JsonObject sessionObject = new JsonObject();
                    sessionObject.addProperty("email", email);
                    sessionObject.addProperty("loginTime", loginTime);
                    // set(session:<id>, <serialized session json>, ttl): this is our login session store.
                    RedisUtil.set("session:" + sessionId, sessionObject.toString(), SESSION_TTL_SECONDS);

                    Cookie sessionCookie = new Cookie("redisSessionId", sessionId);
                    sessionCookie.setHttpOnly(true);
                    sessionCookie.setPath("/");
                    sessionCookie.setMaxAge(SESSION_TTL_SECONDS);
                    response.addCookie(sessionCookie);
                }
                else {
                    // Login fail
                    responseJsonObject.addProperty("status", "fail");
                    // Log to localhost log
                    request.getServletContext().log("Login failed");
                    responseJsonObject.addProperty("message", "incorrect password");
                }
            }
            else {
                // Login fail
                responseJsonObject.addProperty("status", "fail");
                // Log to localhost log
                request.getServletContext().log("Login failed");
                responseJsonObject.addProperty("message", "employee email " + email + " doesn't exist");
            }
            response.getWriter().write(responseJsonObject.toString());

            rs.close();
            statement.close();

        } catch (Exception e) {
            e.printStackTrace();
            responseJsonObject.addProperty("status", "error");
            responseJsonObject.addProperty("message", "Server error");
            request.getServletContext().log("Login error", e);
            response.getWriter().write(responseJsonObject.toString());
        }

        out.close();
    }


}
