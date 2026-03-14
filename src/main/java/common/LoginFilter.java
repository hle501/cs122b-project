package common;//package main.java;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.http.Cookie;

/**
 * Servlet Filter implementation class common.LoginFilter
 */

@WebFilter(filterName = "common.LoginFilter", urlPatterns = "/*")
public class LoginFilter implements Filter {
    private final ArrayList<String> allowedURIs = new ArrayList<>();
    private static final int SESSION_TTL_SECONDS = 24 * 60 * 60;
    /**
     * @see Filter#doFilter(ServletRequest, ServletResponse, FilterChain)
     */
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;



        String uri = httpRequest.getRequestURI(); //.toLowerCase();
        System.out.println("common.LoginFilter: " + uri);

        if (uri.endsWith("/api/login")) {
            chain.doFilter(request, response);
            return;
        }

        boolean allowed = isUrlAllowedWithoutLogin(uri);
        System.out.println("URI: " + uri + " | Allowed: " + allowed);

        /**
        // Allow static resources
        if (uri.contains("/css/") || uri.contains("/js/") || uri.contains("/images/")
                || uri.contains("/bootstrap/") || uri.contains("/jquery/")) {
            chain.doFilter(request, response);
            return;
        }

        // Allow login page and login API
        if (uri.endsWith("login.html") || uri.endsWith("login.js") || uri.endsWith("/api/login")) {
            chain.doFilter(request, response);
            return;
        }
        */


        // Check if this URL is allowed to access without logging in
        if (this.isUrlAllowedWithoutLogin(uri)) {
            // Keep default action: pass along the filter chain
            chain.doFilter(request, response);
            return;
        }

        // Redirect to login page if the "user" attribute doesn't exist in session
        String sessionId = getCookieValue(httpRequest, "redisSessionId");
        if (sessionId == null) {
        //if (httpRequest.getSession().getAttribute("user") == null) {

        //if (httpRequest.getSession(false) == null ||
        //        httpRequest.getSession(false).getAttribute("user") == null) {

            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login.html");
            return;
        }

        String sessionKey = "session:" + sessionId;
        String sessionJson = common.RedisUtil.get(sessionKey);

        if (sessionJson == null || sessionJson.isEmpty()) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login.html");
            return;
        }

        // Parse the JSON and attach it to the request so the Servlet can see it
        JsonObject sessionObject = JsonParser.parseString(sessionJson).getAsJsonObject();
        request.setAttribute("username", sessionObject.get("username").getAsString());
        request.setAttribute("loginTime", sessionObject.get("loginTime").getAsString());

// Now let the request proceed to the MovieListServlet
        //chain.doFilter(request, response);


        //JsonObject sessionObject = JsonParser.parseString(sessionJson).getAsJsonObject();

        //String userRole = sessionObject.has("role") ? sessionObject.get("role").getAsString() : "customer";
        if (uri.toLowerCase().contains("_dashboard")) {
            // Assume you stored a 'login.User' object or a 'role' string in the session
            // If the role isn't 'employee', block them
            //String userRole = (String) httpRequest.getSession().getAttribute("role");
            String userRole = sessionObject.has("role") ? sessionObject.get("role").getAsString() : "customer";
            if (!"employee".equals(userRole)) {
                // Redirect customers away from the dashboard
                String referrer = httpRequest.getHeader("Referer");

                // Safety Check: If there is no referrer (e.g. they typed it in a fresh tab),
                // fallback to the main page so they don't get stuck.
                if (referrer == null || referrer.contains("_dashboard")) {
                    referrer = httpRequest.getContextPath() + "/index.html";
                }

                System.out.println("Unauthorized access to dashboard. Redirecting back to: " + referrer);
                httpResponse.sendRedirect(referrer+ "?error=unauthorized");
                //httpResponse.sendRedirect(httpRequest.getContextPath() + "/index.html");
                return;
            }
        }
        chain.doFilter(request, response);

    }

    private boolean isUrlAllowedWithoutLogin(String uri) {
        /*
         Setup your own rules here to allow accessing some resources without logging in
         Always allow your own login related requests(html, js, servlet, etc..)
         You might also want to allow some CSS files, etc..
         */




        /**
        return uri.endsWith("login.html")
                || uri.endsWith("login.js")
                || uri.endsWith("/api/login")

                // public browsing
                || uri.contains("movie-list.html")
                || uri.contains("single-movie.html")
                || uri.contains("single-star.html")
                || uri.contains("/api/genres")
                || uri.contains("/api/movies")
                || uri.contains("/api/stars")

                || uri.contains("css")
                || uri.contains("js")
                || uri.contains("bootstrap")
                || uri.contains("jquery");*/
        //return allowedURIs.stream().anyMatch(uri.toLowerCase()::endsWith);
        return allowedURIs.stream().anyMatch(allowed -> uri.endsWith(allowed));
    }

    public void init(FilterConfig fConfig) {
        allowedURIs.add("/login.html");
        allowedURIs.add("/login.js");
        allowedURIs.add("/api/login");
        common.RedisUtil.init();
    }

    private String getCookieValue(HttpServletRequest request, String cookieName) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals(cookieName)) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    public void destroy() {
        // ignored.
    }

}


