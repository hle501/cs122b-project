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

@WebServlet(name = "PaymentServlet", urlPatterns = "/api/payment")
public class PaymentServlet extends HttpServlet {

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

        //HttpSession session = request.getSession();
        HttpSession session = request.getSession(false); // do not create new
        if (session == null || session.getAttribute("customerId") == null) {
            JsonObject json = new JsonObject();
            json.addProperty("status", "fail");
            json.addProperty("message", "You must log in first");
            response.setContentType("application/json");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write(json.toString());
            //response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "You must log in first");
            return;
        }

        Map<String, ShoppingCartServlet.CartItem> cart =  (Map<String, ShoppingCartServlet.CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Cart is empty");
            return;
        }

        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String cardNumber = request.getParameter("cardNumber");
        String expiration = request.getParameter("expiration");

        // Get a connection from dataSource and let resource manager close the connection after usage.
        //Connection conn = null;
        try (Connection conn = dataSource.getConnection()) {
            //conn = dataSource.getConnection();
            conn.setAutoCommit(false);

            String checkQuery = "SELECT id FROM creditcards " +
                    "WHERE firstName = ? AND lastName = ? " +
                    "AND id = ? AND expiration = ?";

            PreparedStatement ps = conn.prepareStatement(checkQuery);
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, cardNumber);
            //ps.setString(4, expiration);
            ps.setDate(4, java.sql.Date.valueOf(expiration));

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                conn.rollback();
                //response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                //        "Invalid credit card information");
                JsonObject json = new JsonObject();
                json.addProperty("status", "fail");
                json.addProperty("message", "Invalid credit card information");

                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write(json.toString());

                return;
            }

            String salesQuery = "INSERT INTO sales (customerId, movieId, salesDate)" +
                    "VALUES (?, ?, CURDATE())";

            int customerId = (int) session.getAttribute("customerId");
            PreparedStatement salesStatement = conn.prepareStatement(salesQuery, Statement.RETURN_GENERATED_KEYS);


            JsonArray orderItems = new JsonArray();
            double total = 0.0;

            for (ShoppingCartServlet.CartItem cartItem : cart.values()) {

                JsonObject obj = new JsonObject();
                JsonArray saleIds = new JsonArray();
                obj.addProperty("movieId", cartItem.movieId);
                obj.addProperty("title", cartItem.title);
                obj.addProperty("quantity", cartItem.quantity);
                obj.addProperty("price", cartItem.price);
                total += cartItem.price * cartItem.quantity;

                for (int i = 0; i < cartItem.quantity; ++i) {
                    salesStatement.setInt(1, customerId);
                    salesStatement.setString(2, cartItem.movieId);
                    salesStatement.executeUpdate();

                    ResultSet keys = salesStatement.getGeneratedKeys();
                    if (keys.next()) {
                        saleIds.add(keys.getInt(1));
                    }
                    keys.close();
                }
                obj.add("saleIds", saleIds);
                orderItems.add(obj);
            }

            session.setAttribute("orderItems", orderItems);
            session.setAttribute("orderTotal", total);
            //session.setAttribute("saleIds", saleIds);




            rs.close();
            ps.close();
            salesStatement.close();

            conn.commit();
            session.removeAttribute("cart");

            JsonObject responseJson = new JsonObject();
            responseJson.addProperty("status", "success");
            out.write(responseJson.toString());
            response.setStatus(HttpServletResponse.SC_OK);

        }catch (Exception e) {
            //if (conn != null) try { conn.rollback(); } catch (Exception ignored) {}
            // Write error message JSON object to output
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
