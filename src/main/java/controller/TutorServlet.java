package controller;

import dao.AvailabilityDAO;
import dao.SessionDAO;
import dao.TutorDAO;
import model.Availability;
import model.BookingSession;
import model.SessionFilter;
import model.Tutor;
import util.BookingException;
import util.FormHelper;
import util.PasswordUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static util.FormHelper.str;
import static util.FormHelper.toInt;

/** Tutor portal: profile, availability, booking requests and own sessions only. */
@WebServlet("/tutor/*")
public class TutorServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private final TutorDAO tutorDAO = new TutorDAO();
    private final SessionDAO sessionDAO = new SessionDAO();
    private final AvailabilityDAO availabilityDAO = new AvailabilityDAO();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String path, boolean post) throws Exception {
        switch (path) {
            case "/": case "/dashboard": dashboard(req, resp); break;
            case "/profile": profile(req, resp); break;
            case "/profile/save": if (postOnly(post, resp)) saveProfile(req, resp); break;
            case "/availability": availability(req, resp); break;
            case "/availability/add": if (postOnly(post, resp)) addSlot(req, resp); break;
            case "/availability/delete": if (postOnly(post, resp)) deleteSlot(req, resp); break;
            case "/requests": requests(req, resp); break;
            case "/requests/respond": if (postOnly(post, resp)) respond(req, resp); break;
            case "/sessions": sessions(req, resp); break;
            case "/sessions/status": if (postOnly(post, resp)) changeStatus(req, resp); break;
            default: resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void dashboard(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int tid = userId(req);
        page(req, "Tutor Dashboard", "dashboard");
        Map<String, Integer> counts = sessionDAO.statusCounts(tid, null);
        SessionFilter f = new SessionFilter();
        f.setTutorId(tid);
        f.setLimit(6);
        req.setAttribute("counts", counts);
        req.setAttribute("totalBookings", counts.values().stream().mapToInt(Integer::intValue).sum());
        req.setAttribute("upcoming", sessionDAO.countUpcoming(tid, null));
        req.setAttribute("sessionList", sessionDAO.search(f));
        req.setAttribute("slots", availabilityDAO.findByTutor(tid));
        forward(req, resp, "tutor/dashboard.jsp");
    }

    private void profile(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        page(req, "My Profile", "profile");
        req.setAttribute("tutor", tutorDAO.findById(userId(req)));
        forward(req, resp, "tutor/profile.jsp");
    }

    private void saveProfile(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int tid = userId(req);
        List<String> errors = new ArrayList<>();
        Tutor t = FormHelper.parseTutor(req, errors, false);
        t.setTutorId(tid);                                   // never trust an id coming from the form
        if (errors.isEmpty() && tutorDAO.emailExists(t.getEmail(), tid)) errors.add("This email is already registered.");
        if (!errors.isEmpty()) {
            page(req, "My Profile", "profile");
            req.setAttribute("tutor", t);
            req.setAttribute("errors", errors);
            forward(req, resp, "tutor/profile.jsp");
            return;
        }
        tutorDAO.update(t);
        if (!t.getPassword().isEmpty()) tutorDAO.updatePassword(tid, PasswordUtil.hash(t.getPassword()));
        req.getSession().setAttribute("userName", t.getFullName());
        flash(req, "success", "Profile updated successfully.");
        redirect(req, resp, "/tutor/profile");
    }

    private void availability(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        page(req, "My Availability", "availability");
        req.setAttribute("slots", availabilityDAO.findByTutor(userId(req)));
        forward(req, resp, "tutor/availability.jsp");
    }

    private void addSlot(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String day = str(req, "dayOfWeek");
        try {
            LocalTime start = LocalTime.parse(str(req, "startTime"));
            LocalTime end = LocalTime.parse(str(req, "endTime"));
            if (!AvailabilityDAO.DAYS.contains(day)) throw new BookingException("Please select a valid day.");
            if (!end.isAfter(start)) throw new BookingException("End time must be after start time.");
            Availability a = new Availability();
            a.setTutorId(userId(req));
            a.setDayOfWeek(day);
            a.setStartTime(start);
            a.setEndTime(end);
            availabilityDAO.add(a);
            flash(req, "success", "Availability slot added.");
        } catch (DateTimeParseException e) {
            flash(req, "danger", "Please enter valid start and end times.");
        } catch (BookingException e) {
            flash(req, "danger", e.getMessage());
        }
        redirect(req, resp, "/tutor/availability");
    }

    private void deleteSlot(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        boolean ok = availabilityDAO.delete(toInt(str(req, "id"), 0), userId(req));
        flash(req, ok ? "success" : "danger", ok ? "Slot removed." : "Slot not found.");
        redirect(req, resp, "/tutor/availability");
    }

    private void requests(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        page(req, "Booking Requests", "requests");
        SessionFilter f = new SessionFilter();
        f.setTutorId(userId(req));
        f.setStatus("Pending");
        req.setAttribute("sessionList", sessionDAO.search(f));
        forward(req, resp, "tutor/requests.jsp");
    }

    private void respond(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        boolean approve = "approve".equals(str(req, "decision"));
        String status = approve ? "Approved" : "Rejected";
        try {
            sessionDAO.updateStatus(toInt(str(req, "id"), 0), userId(req), null, status, null, Collections.singleton("Pending"));
            flash(req, "success", "Booking request " + status.toLowerCase() + ".");
        } catch (BookingException e) {
            flash(req, "danger", e.getMessage());
        }
        redirect(req, resp, "/tutor/requests");
    }

    private void sessions(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        page(req, "My Sessions", "sessions");
        SessionFilter f = FormHelper.buildFilter(req);
        f.setTutorId(userId(req));
        String view = str(req, "view");
        req.setAttribute("view", "upcoming".equals(view) || "completed".equals(view) ? view : "all");
        req.setAttribute("sessionList", sessionDAO.search(f));
        req.setAttribute("statuses", BookingSession.STATUSES);
        req.setAttribute("filterAction", "/tutor/sessions");
        forward(req, resp, "tutor/sessions.jsp");
    }

    private void changeStatus(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String status = str(req, "status");
        if (!"Completed".equals(status) && !"Cancelled".equals(status)) {
            flash(req, "danger", "Invalid status.");
        } else {
            try {
                sessionDAO.updateStatus(toInt(str(req, "id"), 0), userId(req), null, status, null, Set.of("Approved"));
                flash(req, "success", "Session marked as " + status.toLowerCase() + ".");
            } catch (BookingException e) {
                flash(req, "danger", e.getMessage());
            }
        }
        redirect(req, resp, "/tutor/sessions");
    }
}
