package util;

import model.BookingSession;
import model.Learner;
import model.SessionFilter;
import model.Tutor;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Request parameter parsing + server-side validation shared by all controllers. */
public final class FormHelper {
    private FormHelper() { }

    public static String str(HttpServletRequest r, String name) {
        String v = r.getParameter(name);
        return v == null ? "" : v.trim();
    }

    public static int toInt(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }

    public static Integer intOrNull(String s) {
        try { return s == null || s.trim().isEmpty() ? null : Integer.valueOf(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    public static BigDecimal decimalOrNull(String s) {
        try { return s == null || s.trim().isEmpty() ? null : new BigDecimal(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    /** Splits "Maths, Physics" into a clean list. */
    public static List<String> splitSubjects(String s) {
        List<String> out = new ArrayList<>();
        if (s == null) return out;
        for (String part : s.split(",")) {
            String t = part.trim();
            if (!t.isEmpty()) out.add(t);
        }
        return out;
    }

    private static void maxLen(String v, int max, String label, List<String> err) {
        if (v != null && v.length() > max) err.add(label + " must not exceed " + max + " characters.");
    }

    public static Tutor parseTutor(HttpServletRequest r, List<String> err, boolean passwordRequired) {
        Tutor t = new Tutor();
        t.setTutorId(toInt(str(r, "tutorId"), 0));
        t.setFullName(str(r, "fullName"));
        t.setEmail(str(r, "email").toLowerCase());
        t.setPhone(str(r, "phone"));
        t.setQualification(str(r, "qualification"));
        t.setSpecialization(String.join(", ", splitSubjects(str(r, "specialization"))));
        t.setBio(str(r, "bio"));
        t.setAvailability(str(r, "availability"));
        String pw = r.getParameter("password");
        pw = pw == null ? "" : pw;
        t.setPassword(pw);

        if (t.getFullName().length() < 2) err.add("Full name must be at least 2 characters.");
        maxLen(t.getFullName(), 100, "Full name", err);
        if (!Validator.isEmail(t.getEmail())) err.add("Please enter a valid email address.");
        if (!Validator.isPhone(t.getPhone())) err.add("Phone number must be exactly 10 digits.");
        if (t.getQualification().isEmpty()) err.add("Qualification is required.");
        maxLen(t.getQualification(), 150, "Qualification", err);
        if (t.getSpecialization().isEmpty()) err.add("Enter at least one subject / specialization.");
        maxLen(t.getSpecialization(), 255, "Specialization", err);
        maxLen(t.getAvailability(), 255, "Availability", err);
        maxLen(t.getBio(), 1000, "Bio", err);

        int exp = toInt(str(r, "experienceYears"), -1);
        if (exp < 0 || exp > 60) err.add("Experience must be between 0 and 60 years.");
        t.setExperienceYears(Math.max(exp, 0));

        try {
            BigDecimal rate = new BigDecimal(str(r, "hourlyRate"));
            if (rate.signum() <= 0 || rate.compareTo(new BigDecimal("100000")) > 0)
                err.add("Hourly rate must be greater than 0 and at most 100000.");
            t.setHourlyRate(rate.setScale(2, RoundingMode.HALF_UP));
        } catch (NumberFormatException e) {
            err.add("Hourly rate must be a valid number.");
            t.setHourlyRate(BigDecimal.ZERO);
        }
        checkPassword(r, pw, passwordRequired, err);
        return t;
    }

    public static Learner parseLearner(HttpServletRequest r, List<String> err, boolean passwordRequired) {
        Learner l = new Learner();
        l.setLearnerId(toInt(str(r, "learnerId"), 0));
        l.setFullName(str(r, "fullName"));
        l.setEmail(str(r, "email").toLowerCase());
        l.setPhone(str(r, "phone"));
        l.setEducationLevel(str(r, "educationLevel"));
        l.setPreferredSubject(str(r, "preferredSubject"));
        String pw = r.getParameter("password");
        pw = pw == null ? "" : pw;
        l.setPassword(pw);

        if (l.getFullName().length() < 2) err.add("Full name must be at least 2 characters.");
        maxLen(l.getFullName(), 100, "Full name", err);
        if (!Validator.isEmail(l.getEmail())) err.add("Please enter a valid email address.");
        if (!Validator.isPhone(l.getPhone())) err.add("Phone number must be exactly 10 digits.");
        if (l.getEducationLevel().isEmpty()) err.add("Education level is required.");
        maxLen(l.getEducationLevel(), 50, "Education level", err);
        maxLen(l.getPreferredSubject(), 100, "Preferred subject", err);
        checkPassword(r, pw, passwordRequired, err);
        return l;
    }

    private static void checkPassword(HttpServletRequest r, String pw, boolean required, List<String> err) {
        if (required || !pw.isEmpty()) {
            if (!Validator.isValidPassword(pw))
                err.add("Password must be 6-64 characters and contain at least one letter and one number.");
            String confirm = r.getParameter("confirmPassword");
            if (confirm != null && !confirm.equals(pw)) err.add("Password and confirmation do not match.");
        }
    }

    /** Builds a SessionFilter from q / status / date / view request parameters. */
    public static SessionFilter buildFilter(HttpServletRequest r) {
        SessionFilter f = new SessionFilter();
        f.setKeyword(str(r, "q"));
        String st = str(r, "status");
        if (BookingSession.STATUSES.contains(st)) f.setStatus(st);
        String d = str(r, "date");
        if (!d.isEmpty()) {
            try { f.setDate(LocalDate.parse(d)); } catch (DateTimeParseException ignored) { /* ignore bad date */ }
        }
        String view = str(r, "view");
        if ("upcoming".equals(view)) f.setUpcomingOnly(true);
        else if ("completed".equals(view) && f.getStatus() == null) f.setStatus("Completed");
        return f;
    }
}
