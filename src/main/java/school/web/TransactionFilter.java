package school.web;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;

/** Saves the changes of a successful request and cancels the changes of a failed one. */
public class TransactionFilter implements Filter {
    private final Object writeLock = new Object();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if ("GET".equals(((HttpServletRequest) request).getMethod())) {
            process(request, response, chain);
        } else {
            // One change at a time: otherwise two students could take the last place together.
            synchronized (writeLock) {
                process(request, response, chain);
            }
        }
    }

    private void process(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        RequestTransaction transaction =
                WebServices.from(request.getServletContext()).transaction();
        try {
            chain.doFilter(request, response);
            transaction.commit();
        } finally {
            transaction.close();
        }
    }
}
