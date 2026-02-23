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
import java.sql.*;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

@WebServlet(name = "AddMovieServlet", urlPatterns = "/_dashboard/api/add_movie")
public class AddMovieServlet extends HttpServlet {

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

        String movieTitle = request.getParameter("movie");
        String movieYear = request.getParameter("year");
        String movieDirector = request.getParameter("director");
        String starName = request.getParameter("star");
        String starDOB = request.getParameter("birth");
        String genreName = request.getParameter("genre");

        // Get a connection from dataSource and let resource manager close the connection after usage.

        try (Connection conn = dataSource.getConnection()) {

            String sql = "{call add_movie(?, ?, ?, ?, ?, ?, ?)}"; // 7 parameters
            CallableStatement statement = conn.prepareCall(sql);
            statement.setString(1, movieTitle);
            statement.setInt(2, Integer.parseInt(movieYear));
            statement.setString(3, movieDirector);
            statement.setString(4, starName);
            //statement.setString(5, starDOB);

            if (starDOB == null || starDOB.trim().isEmpty()) {
                statement.setNull(5, java.sql.Types.INTEGER);
            } else {
                try {
                    statement.setInt(5, Integer.parseInt(starDOB));
                } catch (NumberFormatException e) {
                    statement.setNull(5, java.sql.Types.INTEGER);
                }
            }

            statement.setString(6, genreName);

            statement.registerOutParameter(7, java.sql.Types.VARCHAR);
            statement.execute();
            String resultMessage = statement.getString(7);

            statement.close();

            JsonObject responseJson = new JsonObject();
            if (resultMessage != null && resultMessage.startsWith("Error")) {
                responseJson.addProperty("status", "fail");
            } else {
                responseJson.addProperty("status", "success");
            }
            responseJson.addProperty("message", resultMessage);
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
