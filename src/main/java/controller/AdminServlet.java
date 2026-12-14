package controller;

import dao.AvailabilityDAO;
import dao.LearnerDAO;
import dao.SessionDAO;
import dao.TutorDAO;
import model.BookingSession;
import model.Learner;
import model.SessionFilter;
import model.Tutor;
import util.BookingException;
import util.FormHelper;
import util.PasswordUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static util.FormHelper.decimalOrNull;
import static util.FormHelper.intOrNull;
import static util.FormHelper.str;
import static util.FormHelper.toInt;

/** All administrator actions: dashboard, tutor / learner CRUD, session monitoring. */
@WebServlet("/admin/*")
public class AdminServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final TutorDAO tutorDAO = new TutorDAO();
    private final LearnerDAO learnerDAO = new LearnerDAO();
    private final SessionDAO sessionDAO = new SessionDAO();
    private final AvailabilityDAO availabilityDAO = new AvailabilityDAO();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String path, boolean post) throws Exception {
        switch (path) {
            case "/": case "/dashboard": dashboard(req, resp); break;
            case "/tutors": listTutors(req, resp); break;
            case "/tutors/form": tutorForm(req, resp); break;
            case "/tutors/view": viewTutor(req, resp); break;
            case "/tutors/save": if (postOnly(post, resp)) saveTutor(req, resp); break;
            case "/tutors/delete": if (postOnly(post, resp)) deleteTutor(req, resp); break;
            case "/learners": listLearners(req, resp); break;
            case "/learners/form": learnerForm(req, resp); break;
            case "/learners/view": viewLearner(req, resp); break;
            case "/learners/save": if (postOnly(post, resp)) saveLearner(req, resp); break;
            case "/learners/delete": if (postOnly(post, resp)) deleteLearner(req, resp); break;
            case "/sessions": listSessions(req, resp); break;
            case "/sessions/status": if (postOnly(post, resp)) updateSessionStatus(req, resp); break;
            case "/sessions/delete": if (postOnly(post, resp)) deleteSession(req, resp); break;
            default: resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /* ----------------------------- dashboard ----------------------------- */
    private void dashboard(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        page(req, "Admin Dashboard", "dashboard");
        Map<String, Integer> counts = sessionDAO.statusCounts(null, null);
        int total = counts.values().stream().mapToInt(Integer::intValue).sum();
        SessionFilter f = new SessionFilter();
        f.setLimit(6);
        req.setAttribute("totalTutors", tutorDAO.count());
        req.setAttribute("totalLearners", learnerDAO.count());
        req.setAttribute("totalSessions", total);
        req.setAttribute("counts", counts);
        req.setAttribute("sessionList", sessionDAO.search(f));
        forward(req, resp, "admin/dashboard.jsp");
    }

    /* ------------------------------- tutors ------------------------------- */
    private void listTutors(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        page(req, "Manage Tutors", "tutors");
        req.setAttribute("tutors", tutorDAO.search(str(req, "q"), str(req, "subject"),
                intOrNull(str(req, "minExp")), decimalOrNull(str(req, "maxRate"))));
        req.setAttribute("subjects", tutorDAO.allSubjects());
        forward(req, resp, "admin/tutors.jsp");
    }

    private void tutorForm(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int id = toInt(str(req, "id"), 0);
        Tutor t = id > 0 ? tutorDAO.findById(id) : new Tutor();
        if (t == null) { flash(req, "danger", "Tutor not found."); redirect(req, resp, "/admin/tutors"); return; }
        page(req, id > 0 ? "Edit Tutor" : "Add Tutor", "tutors");
        req.setAttribute("tutor", t);
        forward(req, resp, "admin/tutor-form.jsp");
    }

    private void viewTutor(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Tutor t = tutorDAO.findById(toInt(str(req, "id"), 0));
        if (t == null) { flash(req, "danger", "Tutor not found."); redirect(req, resp, "/admin/tutors"); return; }
        page(req, "Tutor Profile", "tutors");
        req.setAttribute("tutor", t);
        req.setAttribute("slots", availabilityDAO.findByTutor(t.getTutorId()));
        forward(req, resp, "admin/tutor-view.jsp");
    }

    private void saveTutor(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        List<String> errors = new ArrayList<>();
        int id = toInt(str(req, "tutorId"), 0);
        Tutor t = FormHelper.parseTutor(req, errors, id == 0);
        if (errors.isEmpty() && tutorDAO.emailExists(t.getEmail(), id)) errors.add("This email is already registered.");
        if (!errors.isEmpty()) {
            page(req, id > 0 ? "Edit Tutor" : "Add Tutor", "tutors");
            req.setAttribute("tutor", t);
            req.setAttribute("errors", errors);
            forward(req, resp, "admin/tutor-form.jsp");
            return;
        }
        String raw = t.getPassword();
        if (id == 0) {
            t.setPassword(PasswordUtil.hash(raw));
            tutorDAO.add(t);
            flash(req, "success", "Tutor added successfully.");
        } else {
            tutorDAO.update(t);
            if (!raw.isEmpty()) tutorDAO.updatePassword(id, PasswordUtil.hash(raw));
            flash(req, "success", "Tutor updated successfully.");
        }
        redirect(req, resp, "/admin/tutors");
    }

    private void deleteTutor(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        boolean ok = tutorDAO.delete(toInt(str(req, "id"), 0));
        flash(req, ok ? "success" : "danger", ok ? "Tutor deleted (their sessions were removed too)." : "Tutor not found.");
        redirect(req, resp, "/admin/tutors");
    }

    /* ------------------------------ learners ------------------------------ */
    private void listLearners(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        page(req, "Manage Learners", "learners");
        req.setAttribute("learners", learnerDAO.search(str(req, "q")));
        forward(req, resp, "admin/learners.jsp");
    }

    private void learnerForm(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int id = toInt(str(req, "id"), 0);
        Learner l = id > 0 ? learnerDAO.findById(id) : new Learner();
        if (l == null) { flash(req, "danger", "Learner not found."); redirect(req, resp, "/admin/learners"); return; }
        page(req, id > 0 ? "Edit Learner" : "Add Learner", "learners");
        req.setAttribute("learner", l);
        forward(req, resp, "admin/learner-form.jsp");
    }

    private void viewLearner(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Learner l = learnerDAO.findById(toInt(str(req, "id"), 0));
        if (l == null) { flash(req, "danger", "Learner not found."); redirect(req, resp, "/admin/learners"); return; }
        page(req, "Learner Profile", "learners");
        SessionFilter f = new SessionFilter();
        f.setLearnerId(l.getLearnerId());
        req.setAttribute("learner", l);
        req.setAttribute("sessionList", sessionDAO.search(f));
        forward(req, resp, "admin/learner-view.jsp");
    }

    private void saveLearner(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        List<String> errors = new ArrayList<>();
        int id = toInt(str(req, "learnerId"), 0);
        Learner l = FormHelper.parseLearner(req, errors, id == 0);
        if (errors.isEmpty() && learnerDAO.emailExists(l.getEmail(), id)) errors.add("This email is already registered.");
        if (!errors.isEmpty()) {
            page(req, id > 0 ? "Edit Learner" : "Add Learner", "learners");
            req.setAttribute("learner", l);
            req.setAttribute("errors", errors);
            forward(req, resp, "admin/learner-form.jsp");
            return;
        }
        String raw = l.getPassword();
        if (id == 0) {
            l.setPassword(PasswordUtil.hash(raw));
            learnerDAO.add(l);
            flash(req, "success", "Learner added successfully.");
        } else {
            learnerDAO.update(l);
            if (!raw.isEmpty()) learnerDAO.updatePassword(id, PasswordUtil.hash(raw));
            flash(req, "success", "Learner updated successfully.");
        }
        redirect(req, resp, "/admin/learners");
    }

    private void deleteLearner(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        boolean ok = learnerDAO.delete(toInt(str(req, "id"), 0));
        flash(req, ok ? "success" : "danger", ok ? "Learner deleted (their sessions were removed too)." : "Learner not found.");
        redirect(req, resp, "/admin/learners");
    }

    /* ------------------------------ sessions ------------------------------ */
    private void listSessions(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        page(req, "All Sessions", "sessions");
        req.setAttribute("sessionList", sessionDAO.search(FormHelper.buildFilter(req)));
        req.setAttribute("statuses", BookingSession.STATUSES);
        req.setAttribute("filterAction", "/admin/sessions");
        forward(req, resp, "admin/sessions.jsp");
    }

    private void updateSessionStatus(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String status = str(req, "status");
        if (!BookingSession.STATUSES.contains(status)) {
            flash(req, "danger", "Invalid status.");
        } else {
            try {
                sessionDAO.updateStatus(toInt(str(req, "id"), 0), null, null, status, null, null);
                flash(req, "success", "Session status updated to " + status + ".");
            } catch (BookingException e) {
                flash(req, "danger", e.getMessage());
            }
        }
        redirect(req, resp, "/admin/sessions");
    }

    private void deleteSession(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        boolean ok = sessionDAO.delete(toInt(str(req, "id"), 0));
        flash(req, ok ? "success" : "danger", ok ? "Session deleted." : "Session not found.");
        redirect(req, resp, "/admin/sessions");
    }
}
