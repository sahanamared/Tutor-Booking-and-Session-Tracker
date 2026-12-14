package controller;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Common plumbing: routing path, error handling, flash messages, forward / redirect helpers. */
public abstract class BaseServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(BaseServlet.class.getName());

    protected abstract void handle(HttpServletRequest req, HttpServletResponse resp, String path, boolean post) throws Exception;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        run(req, resp, false);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        run(req, resp, true);
    }

    private void run(HttpServletRequest req, HttpServletResponse resp, boolean post) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getPathInfo();
        if (path == null || path.isEmpty()) path = "/";
        if (path.length() > 1 && path.endsWith("/")) path = path.substring(0, path.length() - 1);
        try {
            handle(req, resp, path, post);
        } catch (Exception | LinkageError e) {
            LOG.log(Level.SEVERE, "Request failed: " + req.getRequestURI(), e);
            if (resp.isCommitted()) return;
            boolean db = e instanceof SQLException || e instanceof LinkageError;
            req.setAttribute("errorMessage", db
                    ? "Unable to connect to the database. Please make sure MySQL is running and db.properties is correct."
                    : "Something went wrong while processing your request. Please try again.");
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            forward(req, resp, "error.jsp");
        }
    }

    protected void forward(HttpServletRequest req, HttpServletResponse resp, String view) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view).forward(req, resp);
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /** type = success | danger | warning | info */
    protected void flash(HttpServletRequest req, String type, String message) {
        HttpSession s = req.getSession();
        s.setAttribute("flashType", type);
        s.setAttribute("flashMsg", message);
    }

    protected boolean postOnly(boolean post, HttpServletResponse resp) throws IOException {
        if (!post) resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        return post;
    }

    protected int userId(HttpServletRequest req) {
        return (Integer) req.getSession().getAttribute("userId");
    }

    protected void page(HttpServletRequest req, String title, String active) {
        req.setAttribute("pageTitle", title);
        req.setAttribute("active", active);
    }
}
