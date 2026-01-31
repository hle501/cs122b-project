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
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

@WebServlet(name = "ShoppingCartServlet", urlPatterns = "/api/cart")
public class ShoppingCartServlet extends HttpServlet {

    public static class CartItem {
        public String movieId;
        public String title;
        public int quantity;
        public double price;

        public CartItem(String movieId, String title, int quantity, double price) {
            this.movieId = movieId;
            this.title = title;
            this.quantity = quantity;
            this.price = price;
        }
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        HttpSession session = request.getSession();

        Map<String, CartItem> cart =  (Map<String, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }

        JsonArray items = new JsonArray();
        double total = 0.0;

        for (CartItem item: cart.values()) {
            String movieId = item.movieId;
            String title = item.title;
            int quantity = item.quantity;
            double price = item.price;

            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("movieId", movieId);
            jsonObject.addProperty("title", title);
            jsonObject.addProperty("quantity", quantity);
            jsonObject.addProperty("price", price);
            total += price * quantity;
            items.add(jsonObject);
        }
        JsonObject jsonResponse = new JsonObject();
        jsonResponse.add("items", items);
        jsonResponse.addProperty("total", total);

        response.setContentType("application/json"); // Response mime type
        request.getServletContext().log("getting shopping cart items");
        // Output stream to STDOUT
        PrintWriter out = response.getWriter();
        out.write(jsonResponse.toString());
        response.setStatus(200);
    }

    // POST: add/update/remove
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();

        Map<String, CartItem> cart =  (Map<String, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }

        String movieId = request.getParameter("movieId");
        String action = request.getParameter("action");

        if (movieId == null || action == null) {
            response.sendError(400, "Missing parameters");
            return;
        }

        CartItem item = cart.get(movieId);


        switch (action) {
            case "add":
                String title = request.getParameter("title");
                if (item == null){
                    double price = (Math.abs(movieId.hashCode()) % 10) + 10;
                    cart.put(movieId, new CartItem(movieId, title, 1, price));
                } else {
                    item.quantity++;
                }
                break;
            case "inc":
                if (item != null) {
                    item.quantity++;
                }
                break;
            case "dec":
                if (item != null) {
                    if (item.quantity > 1) item.quantity--;
                    else cart.remove(movieId);
                }
                break;
            case "remove":
                cart.remove(movieId);
                break;
        }

        session.setAttribute("cart", cart);

        JsonObject result = new JsonObject();
        result.addProperty("status", "success");

        response.setContentType("application/json");
        response.getWriter().write(result.toString());

        response.setStatus(HttpServletResponse.SC_OK);
    }

}
