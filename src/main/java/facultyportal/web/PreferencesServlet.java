package facultyportal.web;

import facultyportal.model.Term;
import facultyportal.security.CurrentUser;
import facultyportal.service.PreferenceService;
import facultyportal.service.UserError;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;

/** Teaching staff pick the subjects and time of day they'd like to teach. */
@WebServlet("/subjects")
public final class PreferencesServlet extends Page {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CurrentUser user = user(req);
        PreferenceService prefs = app().preferences();
        Term open = prefs.openTerm(user.departmentId());
        Term shown = open != null ? open : Term.parse(req.getParameter("term"));
        if (shown == null) {
            shown = Term.ODD;
        }
        req.setAttribute("open", open);
        req.setAttribute("shown", shown);
        req.setAttribute("terms", Term.values());
        req.setAttribute("catalogue", prefs.catalogue(shown, true));
        if (req.getAttribute("choices") == null) {
            req.setAttribute("choices", prefs.choices(user));
        }
        req.setAttribute("slots", PreferenceService.SLOTS);
        req.setAttribute("min", PreferenceService.MIN_SUBJECTS);
        render(req, resp, "subjects");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] subjects = req.getParameterValues("subject");
        try {
            app().preferences().save(user(req), subjects, req.getParameter("slot"));
            flash(req, "ok", "Your preferences are saved. You can change them until the coordinator closes them.");
            redirect(req, resp, "/subjects");
        } catch (UserError e) {
            req.setAttribute("error", e.getMessage());
            HashSet<Integer> picked = new HashSet<>();
            if (subjects != null) {
                Arrays.stream(subjects).forEach(v -> {
                    try {
                        picked.add(Integer.parseInt(v));
                    } catch (NumberFormatException ignored) {
                        // not shown again
                    }
                });
            }
            req.setAttribute("choices", new PreferenceService.Choices(picked, req.getParameter("slot")));
            doGet(req, resp);
        }
    }
}
