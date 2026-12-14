package filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/** Role-based access control: /admin/* needs role admin, /tutor/* needs tutor, /learner/* needs learner. */
@WebFilter(urlPatterns = {"/admin/*", "/tutor/*", "/learner/*"})
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException { }

    @Override
    public void destroy() { }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        String role = session == null ? null : (String) session.getAttribute("role");
        String required = req.getServletPath().substring(1);

        if (role == null) {
            resp.sendRedirect(req.getContextPath() + "/login?role=" + required);
            return;
        }
        if (!role.equals(required)) {
            resp.sendRedirect(req.getContextPath() + "/" + role + "/dashboard");
            return;
        }
        // Prevent back-button access to protected pages after logout.
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);
        chain.doFilter(request, response);
    }
}
