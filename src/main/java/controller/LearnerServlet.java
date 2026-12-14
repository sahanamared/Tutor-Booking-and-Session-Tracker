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
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static util.FormHelper.decimalOrNull;
import static util.FormHelper.intOrNull;
import static util.FormHelper.str;
import static util.FormHelper.toInt;

/** Learner portal: browse tutors, book, track and cancel own sessions only. */
@WebServlet("/learner/*")
public class LearnerServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private static final List<Integer> DURATIONS = Arrays.asList(30, 60, 90, 120, 150, 180);
    private final TutorDAO tutorDAO = new TutorDAO();
    private final LearnerDAO learnerDAO = new LearnerDAO();
    private final SessionDAO sessionDAO = new SessionDAO();
    private final AvailabilityDAO availabilityDAO = new AvailabilityDAO();

    @Override
    protected void handle(HttpServletRequest req, HttpServletResponse resp, String path, boolean post) throws Exception {
        switch (path) {
            case "/": case "/dashboard": dashboard(req, resp); break;
            case "/tutors": tutors(req, resp); break;
            case "/tutors/view": viewTutor(req, resp); break;
            case "/book": if (post) submitBooking(req, resp); else bookForm(req, resp); break;
            case "/confirmation": confirmation(req, resp); break;
            case "/bookings": bookings(req, resp); break;
            case "/cancel": if (postOnly(post, resp)) cancel(req, resp); break;
            case "/profile": profile(req, resp); break;
            case "/profile/save": if (postOnly(post, resp)) saveProfile(req, resp); break;
            default: resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void dashboard(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int lid = userId(req);
        page(req, "Learner Dashboard", "dashboard");
        Map<String, Integer> counts = sessionDAO.statusCounts(null, lid);
        SessionFilter f = new SessionFilter();
        f.setLearnerId(lid);
        f.setLimit(6);
        req.setAttribute("availableTutors", tutorDAO.count());
        req.setAttribute("counts", counts);
        req.setAttribute("totalBookings", counts.values().stream().mapToInt(Integer::intValue).sum());
        req.setAttribute("upcoming", sessionDAO.countUpcoming(null, lid));
        req.setAttribute("sessionList", sessionDAO.search(f));
        forward(req, resp, "learner/dashboard.jsp");
    }

    private void tutors(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        page(req, "Browse Tutors", "tutors");
        req.setAttribute("tutors", tutorDAO.search(str(req, "q"), str(req, "subject"),
                intOrNull(str(req, "minExp")), decimalOrNull(str(req, "maxRate"))));
        req.setAttribute("subjects", tutorDAO.allSubjects());
        forward(req, resp, "learner/tutors.jsp");
    }

    private void viewTutor(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Tutor t = tutorDAO.findById(toInt(str(req, "id"), 0));
        if (t == null) { flash(req, "danger", "Tutor not found."); redirect(req, resp, "/learner/tutors"); return; }
        page(req, "Tutor Profile", "tutors");
        req.setAttribute("tutor", t);
        req.setAttribute("slots", availabilityDAO.findByTutor(t.getTutorId()));
        forward(req, resp, "learner/tutor-profile.jsp");
    }

    private void bookForm(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Tutor t = tutorDAO.findById(toInt(str(req, "tutorId"), 0));
        if (t == null) { flash(req, "danger", "Tutor not found."); redirect(req, resp, "/learner/tutors"); return; }
        showBookForm(req, resp, t, new ArrayList<>());
    }

    private void showBookForm(HttpServletRequest req, HttpServletResponse resp, Tutor t, List<String> errors) throws Exception {
        page(req, "Book a Session", "tutors");
        req.setAttribute("tutor", t);
        req.setAttribute("slots", availabilityDAO.findByTutor(t.getTutorId()));
        req.setAttribute("durations", DURATIONS);
        req.setAttribute("today", LocalDate.now().toString());
        req.setAttribute("errors", errors);
        forward(req, resp, "learner/book.jsp");
    }

    private void submitBooking(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Tutor tutor = tutorDAO.findById(toInt(str(req, "tutorId"), 0));
        if (tutor == null) { flash(req, "danger", "Tutor not found."); redirect(req, resp, "/learner/tutors"); return; }
        List<String> errors = new ArrayList<>();

        final String subject = str(req, "subject");
        if (FormHelper.splitSubjects(tutor.getSpecialization()).stream().noneMatch(x -> x.equalsIgnoreCase(subject)))
            errors.add("Please select a valid subject.");
        LocalDate date = null;
        LocalTime start = null;
        try { date = LocalDate.parse(str(req, "sessionDate")); } catch (DateTimeParseException e) { errors.add("Please select a valid date."); }
        try { start = LocalTime.parse(str(req, "startTime")); } catch (DateTimeParseException e) { errors.add("Please select a valid start time."); }
        int duration = toInt(str(req, "duration"), 0);
        if (!DURATIONS.contains(duration)) errors.add("Please select a valid duration.");
        String remarks = str(req, "remarks");
        if (remarks.length() > 500) errors.add("Notes must not exceed 500 characters.");

        LocalTime end = null;
        if (errors.isEmpty()) {
            end = start.plusMinutes(duration);
            if (!end.isAfter(start)) errors.add("The session must finish before midnight.");
            if (date.isBefore(LocalDate.now()) || (date.equals(LocalDate.now()) && !start.isAfter(LocalTime.now())))
                errors.add("Please choose a future date and time.");
        }
        if (errors.isEmpty()) {
            BookingSession s = new BookingSession();
            s.setTutorId(tutor.getTutorId());
            s.setLearnerId(userId(req));
            s.setSubject(subject);
            s.setSessionDate(date);
            s.setStartTime(start);
            s.setEndTime(end);
            s.setDuration(duration);
            s.setRemarks(remarks.isEmpty() ? null : remarks);
            try {
                int id = sessionDAO.book(s);
                flash(req, "success", "Booking submitted! Waiting for the tutor's approval.");
                redirect(req, resp, "/learner/confirmation?id=" + id);
                return;
            } catch (BookingException e) {
                errors.add(e.getMessage());
            }
        }
        showBookForm(req, resp, tutor, errors);
    }

    private void confirmation(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        BookingSession s = sessionDAO.findById(toInt(str(req, "id"), 0));
        if (s == null || s.getLearnerId() != userId(req)) {
            flash(req, "danger", "Booking not found.");
            redirect(req, resp, "/learner/bookings");
            return;
        }
        page(req, "Booking Confirmation", "bookings");
        req.setAttribute("booking", s);
        forward(req, resp, "learner/confirmation.jsp");
    }

    private void bookings(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        page(req, "My Bookings", "bookings");
        SessionFilter f = FormHelper.buildFilter(req);
        f.setLearnerId(userId(req));
        String view = str(req, "view");
        req.setAttribute("view", "upcoming".equals(view) || "completed".equals(view) ? view : "all");
        req.setAttribute("sessionList", sessionDAO.search(f));
        req.setAttribute("statuses", BookingSession.STATUSES);
        req.setAttribute("filterAction", "/learner/bookings");
        forward(req, resp, "learner/bookings.jsp");
    }

    private void cancel(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        try {
            sessionDAO.updateStatus(toInt(str(req, "id"), 0), null, userId(req), "Cancelled", null, Set.of("Pending", "Approved"));
            flash(req, "success", "Booking cancelled.");
        } catch (BookingException e) {
            flash(req, "danger", e.getMessage());
        }
        redirect(req, resp, "/learner/bookings");
    }

    private void profile(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        page(req, "My Profile", "profile");
        req.setAttribute("learner", learnerDAO.findById(userId(req)));
        forward(req, resp, "learner/profile.jsp");
    }

    private void saveProfile(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int lid = userId(req);
        List<String> errors = new ArrayList<>();
        Learner l = FormHelper.parseLearner(req, errors, false);
        l.setLearnerId(lid);
        if (errors.isEmpty() && learnerDAO.emailExists(l.getEmail(), lid)) errors.add("This email is already registered.");
        if (!errors.isEmpty()) {
            page(req, "My Profile", "profile");
            req.setAttribute("learner", l);
            req.setAttribute("errors", errors);
            forward(req, resp, "learner/profile.jsp");
            return;
        }
        learnerDAO.update(l);
        if (!l.getPassword().isEmpty()) learnerDAO.updatePassword(lid, PasswordUtil.hash(l.getPassword()));
        req.getSession().setAttribute("userName", l.getFullName());
        flash(req, "success", "Profile updated successfully.");
        redirect(req, resp, "/learner/profile");
    }
}
