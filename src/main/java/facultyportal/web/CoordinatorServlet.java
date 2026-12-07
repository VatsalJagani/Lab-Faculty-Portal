package facultyportal.web;

import facultyportal.model.Term;
import facultyportal.security.CurrentUser;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** The subject coordinator opens and closes preferences, sets offered subjects and reads the results. */
@WebServlet(urlPatterns = {"/coordinator/window", "/coordinator/offered", "/coordinator/report",
        "/coordinator/close-term"})
public final class CoordinatorServlet extends Page {
    private static final List<String> VIEWS = List.of("subject", "faculty", "slot");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CurrentUser user = user(req);
        Term open = app().preferences().openTerm(user.departmentId());
        req.setAttribute("open", open);
        req.setAttribute("terms", Term.values());
        Term term = Term.parse(req.getParameter("term"));
        if (term == null) {
            term = open != null ? open : Term.ODD;
        }
        req.setAttribute("shown", term);
        switch (req.getServletPath()) {
            case "/coordinator/window" -> render(req, resp, "coordinator-window");
            case "/coordinator/offered" -> {
                req.setAttribute("catalogue", app().preferences().catalogue(term, false));
                render(req, resp, "coordinator-offered");
            }
            case "/coordinator/report" -> {
                String view = VIEWS.contains(req.getParameter("view")) ? req.getParameter("view") : "subject";
                req.setAttribute("view", view);
                req.setAttribute("rows", app().preferences().report(user, term, view));
                render(req, resp, "coordinator-report");
            }
            case "/coordinator/close-term" -> {
                req.setAttribute("label", app().leave().termLabel());
                render(req, resp, "coordinator-close");
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        CurrentUser user = user(req);
        switch (req.getServletPath()) {
            case "/coordinator/window" -> act(req, resp, "/coordinator/window", "Saved.",
                    () -> app().preferences().setWindow(user, req.getParameter("window")));
            case "/coordinator/offered" -> {
                String term = req.getParameter("term");
                act(req, resp, "/coordinator/offered?term=" + (Term.parse(term) == null ? "odd" : Term.parse(term).dbValue()),
                        "Offered subjects saved.",
                        () -> app().preferences().setOffered(user, term, req.getParameterValues("subject")));
            }
            case "/coordinator/close-term" -> {
                String label = app().preferences().closeTerm(user);
                flash(req, "ok", "Preferences saved under " + label + " and cleared for the next term.");
                redirect(req, resp, "/");
            }
            default -> resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }
}
