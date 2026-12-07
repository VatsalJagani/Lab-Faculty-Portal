package facultyportal.web;

import facultyportal.security.CurrentUser;
import facultyportal.service.LeaveService;
import facultyportal.service.Text;
import facultyportal.service.UserError;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** My leave: balances, requests and their class cover, and earlier terms. */
@WebServlet(urlPatterns = {"/leave", "/leave/apply", "/leave/cancel", "/leave/reassign"})
public final class LeaveServlet extends Page {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CurrentUser user = user(req);
        LeaveService leave = app().leave();
        switch (req.getServletPath()) {
            case "/leave/apply" -> {
                req.setAttribute("kinds", leave.kindsFor(user));
                req.setAttribute("balances", leave.balances(user));
                req.setAttribute("colleagues", leave.colleagues(user));
                req.setAttribute("subjects", leave.subjectNames());
                render(req, resp, "apply");
            }
            case "/leave" -> {
                req.setAttribute("balances", leave.balances(user));
                req.setAttribute("requests", leave.myRequests(user));
                req.setAttribute("colleagues", leave.colleagues(user));
                List<String> terms = leave.pastTerms(user);
                req.setAttribute("pastTerms", terms);
                String term = req.getParameter("term");
                if (term != null && terms.contains(term)) {
                    req.setAttribute("term", term);
                    req.setAttribute("past", leave.pastRequests(user, term));
                }
                render(req, resp, "leave");
            }
            default -> resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CurrentUser user = user(req);
        LeaveService leave = app().leave();
        switch (req.getServletPath()) {
            case "/leave/apply" -> {
                try {
                    leave.apply(user, application(req));
                    flash(req, "ok", "Leave request sent. Colleagues covering your classes are asked first, "
                            + "then your head of department.");
                    redirect(req, resp, "/leave");
                } catch (UserError e) {
                    req.setAttribute("error", e.getMessage());
                    req.setAttribute("form", application(req));
                    doGet(req, resp);
                }
            }
            case "/leave/cancel" -> act(req, resp, "/leave", "Request cancelled. The days are back in your balance.",
                    () -> leave.cancel(user, Text.number(req.getParameter("id"), "a request")));
            case "/leave/reassign" -> act(req, resp, "/leave", "Asked your colleague to take the class.",
                    () -> leave.reassign(user, req.getParameter("slot"), req.getParameter("faculty")));
            default -> resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    private static LeaveService.Application application(HttpServletRequest req) {
        String[] dates = values(req, "slotDate");
        List<LeaveService.SlotForm> slots = new ArrayList<>();
        for (int i = 0; i < dates.length; i++) {
            slots.add(new LeaveService.SlotForm(dates[i], at(req, "slotTime", i), at(req, "slotSemester", i),
                    at(req, "slotDivision", i), at(req, "slotRoom", i), at(req, "slotSubject", i),
                    at(req, "slotFaculty", i)));
        }
        return new LeaveService.Application(req.getParameter("kind"), req.getParameter("start"),
                req.getParameter("end"), req.getParameter("reason"), req.getParameter("address"),
                req.getParameter("remark"), slots);
    }

    private static String[] values(HttpServletRequest req, String name) {
        String[] v = req.getParameterValues(name);
        return v == null ? new String[0] : v;
    }

    private static String at(HttpServletRequest req, String name, int i) {
        String[] v = values(req, name);
        return i < v.length ? v[i] : null;
    }
}
