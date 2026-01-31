import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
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

@WebServlet(name = "ConfirmationServlet", urlPatterns = "/api/confirmation")
public class ConfirmationServlet extends HttpServlet {

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {


        response.setContentType("application/json"); // Response mime type

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        //HttpSession session = request.getSession();

        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Session expired");
            return;
        }

        JsonArray orderItems = (JsonArray) session.getAttribute("orderItems");
        Double orderTotal = (Double) session.getAttribute("orderTotal");
        if (orderItems == null || orderItems.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "No order items in session");
            return;
        }

        if (orderTotal == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "No order total in session");
            return;
        }

        response.setContentType("application/json"); // Response mime type
        request.getServletContext().log("getting confirmation order items");

        JsonObject jsonResult = new JsonObject();
        jsonResult.add("orderItems", orderItems);
        jsonResult.addProperty("orderTotal", orderTotal);

        out.write(jsonResult.toString());
        response.setStatus(HttpServletResponse.SC_OK);
    }
}