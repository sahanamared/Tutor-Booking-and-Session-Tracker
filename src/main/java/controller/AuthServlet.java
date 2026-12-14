package controller;

import dao.AdminDAO;
import dao.LearnerDAO;
import dao.TutorDAO;
import model.Admin;
import model.Learner;
import model.Tutor;
import util.FormHelper;
import util.PasswordUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

/** Login, registration and logout for all three roles. */
@WebServlet(urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final AdminDAO adminDAO = new AdminDAO();
    private final TutorDAO tutorDAO = new TutorDAO();
    private final LearnerDAO learnerDAO = new LearnerDAO();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String path, boolean post) throws Exception {
        switch (req.getServletPath()) {
            case "/logout":
                HttpSession old = req.getSession(false);
                if (old != null) old.invalidate();
                flash(req, "success", "You have been logged out successfully.");
                redirect(req, resp, "/login");
                break;
            case "/register":
                if (post) register(req, resp);
                else showRegister(req, resp, roleParam(req, false), new ArrayList<>());
                break;
            default:
                if (post) login(req, resp);
                else showLogin(req, resp);
        }
    }

    private String roleParam(HttpServletRequest req, boolean allowAdmin) {
        String r = FormHelper.str(req, "role");
        if ("tutor".equals(r) || (allowAdmin && "admin".equals(r))) return r;
        return "learner";
    }

    private void showLogin(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        HttpSession s = req.getSession(false);
        if (s != null && s.getAttribute("role") != null) {
            redirect(req, resp, "/" + s.getAttribute("role") + "/dashboard");
            return;
        }
        req.setAttribute("role", roleParam(req, true));
        forward(req, resp, "login.jsp");
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String role = roleParam(req, true);
        String id = FormHelper.str(req, "email");
        String pw = req.getParameter("password");
        if (id.isEmpty() || pw == null || pw.isEmpty()) {
            loginError(req, resp, role, "Please enter your email and password.");
            return;
        }
        int uid = 0;
        String name = null, hash = null;
        switch (role) {
            case "admin": {
                Admin a = adminDAO.findByLogin(id);
                if (a != null) { uid = a.getAdminId(); name = a.getUsername(); hash = a.getPassword(); }
                break;
            }
            case "tutor": {
                Tutor t = tutorDAO.findByEmail(id.toLowerCase());
                if (t != null) { uid = t.getTutorId(); name = t.getFullName(); hash = t.getPassword(); }
                break;
            }
            default: {
                Learner l = learnerDAO.findByEmail(id.toLowerCase());
                if (l != null) { uid = l.getLearnerId(); name = l.getFullName(); hash = l.getPassword(); }
            }
        }
        if (hash == null || !PasswordUtil.verify(pw, hash)) {
            loginError(req, resp, role, "Invalid email or password.");
            return;
        }
        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate();                // new session id after login (prevents session fixation)
        HttpSession session = req.getSession(true);
        session.setAttribute("userId", uid);
        session.setAttribute("userName", name);
        session.setAttribute("role", role);
        session.setMaxInactiveInterval(30 * 60);
        redirect(req, resp, "/" + role + "/dashboard");
    }

    private void loginError(HttpServletRequest req, HttpServletResponse resp, String role, String msg) throws Exception {
        req.setAttribute("role", role);
        req.setAttribute("error", msg);
        forward(req, resp, "login.jsp");
    }

    private void showRegister(HttpServletRequest req, HttpServletResponse resp, String role, List<String> errors) throws Exception {
        req.setAttribute("role", role);
        req.setAttribute("errors", errors);
        if (req.getAttribute("tutor") == null) req.setAttribute("tutor", new Tutor());
        if (req.getAttribute("learner") == null) req.setAttribute("learner", new Learner());
        forward(req, resp, "register.jsp");
    }

    private void register(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String role = roleParam(req, false);
        List<String> errors = new ArrayList<>();
        if ("tutor".equals(role)) {
            Tutor t = FormHelper.parseTutor(req, errors, true);
            t.setTutorId(0);
            if (errors.isEmpty() && tutorDAO.emailExists(t.getEmail(), 0)) errors.add("This email is already registered.");
            if (!errors.isEmpty()) { req.setAttribute("tutor", t); showRegister(req, resp, role, errors); return; }
            t.setPassword(PasswordUtil.hash(t.getPassword()));
            tutorDAO.add(t);
        } else {
            Learner l = FormHelper.parseLearner(req, errors, true);
            l.setLearnerId(0);
            if (errors.isEmpty() && learnerDAO.emailExists(l.getEmail(), 0)) errors.add("This email is already registered.");
            if (!errors.isEmpty()) { req.setAttribute("learner", l); showRegister(req, resp, role, errors); return; }
            l.setPassword(PasswordUtil.hash(l.getPassword()));
            learnerDAO.add(l);
        }
        flash(req, "success", "Registration successful! Please log in.");
        redirect(req, resp, "/login?role=" + role);
    }
}
