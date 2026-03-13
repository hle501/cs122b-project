package common;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import java.io.*;

@WebFilter(filterName = "common.PerformanceFilter", urlPatterns = "/api/movies")
public class PerformanceFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        long startTimeTS = System.nanoTime();

        // Pass the request along the chain to the movies.MovieListServlet
        chain.doFilter(request, response);

        long endTimeTS = System.nanoTime();
        long elapsedTimeTS = endTimeTS - startTimeTS;

        // Retrieve TJ from the request attribute set by the Servlet
        Object tjAttr = request.getAttribute("elapsedTimeTJ");

        if (tjAttr != null) {
            long elapsedTimeTJ = (long) tjAttr;
            logToFilesystem(elapsedTimeTS, elapsedTimeTJ);
        }
    }

    private void logToFilesystem(long ts, long tj) {
        String logPath = "/var/lib/tomcat10/webapps/cs122b-winter-2026-one/performance_log.txt";

        try (FileWriter fw = new FileWriter(logPath, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(ts + " " + tj);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void destroy() {}
}