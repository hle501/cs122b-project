import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import jakarta.annotation.Resource;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

@WebServlet(name = "AddStarServlet", urlPatterns = "/_dashboard/api/add_star")
public class AddStarServlet extends HttpServlet {

    //@Resource(name = "jdbc/moviedb")
    private DataSource dataSource;
    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    /**
     * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {


        response.setContentType("application/json"); // Response mime type

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();


        String starName = request.getParameter("star");
        String starDOB = request.getParameter("birth");

        // Get a connection from dataSource and let resource manager close the connection after usage.

        try (Connection conn = dataSource.getConnection()) {

            String maxId = "SELECT MAX(id) FROM stars";
            PreparedStatement idStmt = conn.prepareStatement(maxId);
            ResultSet rs = idStmt.executeQuery();

            String newId = "nm0000001"; // Default if table is empty
            if (rs.next()) {
                String lastId = rs.getString(1);
                int lastNum = Integer.parseInt(lastId.substring(2));
                newId = "nm" + (lastNum + 1);
            }

            String insertQuery = "INSERT INTO stars (id, name, birthYear)" +
                    "VALUES (?, ?, ?)";

            PreparedStatement insertStatement = conn.prepareStatement(insertQuery);
            insertStatement.setString(1, newId);
            insertStatement.setString(2, starName);

            if (starDOB == null || starDOB.trim().isEmpty()) {
                insertStatement.setNull(3, java.sql.Types.INTEGER);
            } else {
                try {
                    insertStatement.setInt(3, Integer.parseInt(starDOB));
                } catch (NumberFormatException e) {
                    insertStatement.setNull(3, java.sql.Types.INTEGER);
                }
            }
            //insertStatement.setString(3, starDOB);
            insertStatement.executeUpdate();

            insertStatement.close();

            JsonObject responseJson = new JsonObject();
            responseJson.addProperty("status", "success");
            responseJson.addProperty("message", "Added " + starName + " with ID " + newId);
            out.write(responseJson.toString());
            response.setStatus(HttpServletResponse.SC_OK);

        }catch (Exception e) {
            // Write error message JSON object to output
            e.printStackTrace();
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());
            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            out.close();
        }
    }
}
