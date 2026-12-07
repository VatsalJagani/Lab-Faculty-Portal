package facultyportal.web;

import facultyportal.security.CurrentUser;
import facultyportal.service.AccountService;
import facultyportal.service.Text;
import facultyportal.service.UserError;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Head of department: leave decisions, leave history, staff accounts and the end of the year. */
@WebServlet(urlPatterns = {"/hod/leave", "/hod/leave/decide", "/hod/history", "/hod/year-end", "/hod/staff",
        "/hod/staff/new", "/hod/staff/reset"})
public final class HodServlet extends Page {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CurrentUser hod = user(req);
        switch (req.getServletPath()) {
            case "/hod/leave" -> {
                req.setAttribute("queue", app().leave().hodQueue(hod));
                render(req, resp, "hod-leave");
            }
            case "/hod/history" -> {
                req.setAttribute("staff", app().accounts().staff(hod.departmentId()));
                String who = req.getParameter("user");
                if (who != null && !who.isBlank()) {
                    try {
                        req.setAttribute("history", app().leave().history(hod, who));
                        req.setAttribute("selected", who);
                    } catch (UserError e) {
                        req.setAttribute("error", e.getMessage());
                    }
                }
                render(req, resp, "hod-history");
            }
            case "/hod/year-end" -> {
                req.setAttribute("label", app().leave().termLabel());
                req.setAttribute("pending", app().leave().pendingInDepartment(hod));
                render(req, resp, "hod-year-end");
            }
            case "/hod/staff" -> {
                req.setAttribute("staff", app().accounts().staff(hod.departmentId()));
                render(req, resp, "hod-staff");
            }
            case "/hod/staff/new" -> render(req, resp, "hod-staff-new");
            default -> resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CurrentUser hod = user(req);
        switch (req.getServletPath()) {
            case "/hod/leave/decide" -> {
                boolean approve = "approve".equals(req.getParameter("decision"));
                act(req, resp, "/hod/leave", approve ? "Leave approved." : "Leave rejected. The days are back in their balance.",
                        () -> app().leave().decide(hod, Text.number(req.getParameter("id"), "a request"), approve,
                                req.getParameter("remark")));
            }
            case "/hod/year-end" -> {
                String label = app().leave().closeYear(hod);
                flash(req, "ok", "Leave records saved under " + label + ". Everyone in your department starts from a full balance.");
                redirect(req, resp, "/");
            }
            case "/hod/staff/reset" -> {
                try {
                    String userName = req.getParameter("user");
                    String temporary = app().accounts().resetPassword(hod, userName);
                    flashSecret(req, "New one-time password for " + userName.strip()
                            + ". Share it in person and ask them to change it after signing in.", temporary);
                } catch (UserError e) {
                    flash(req, "error", e.getMessage());
                }
                redirect(req, resp, "/hod/staff");
            }
            case "/hod/staff/new" -> {
                AccountService.NewStaff form = new AccountService.NewStaff(req.getParameter("salutation"),
                        req.getParameter("first"), req.getParameter("middle"), req.getParameter("last"),
                        req.getParameter("gender"), req.getParameter("designation"), req.getParameter("category"),
                        req.getParameter("type"), req.getParameter("role"), req.getParameter("birthDate"),
                        req.getParameter("joinDate"));
                try {
                    AccountService.Created created = app().accounts().addStaff(hod, form);
                    flashSecret(req, "Account " + created.userName() + " is ready. Share this one-time password "
                            + "in person and ask them to change it after signing in.", created.temporaryPassword());
                    redirect(req, resp, "/hod/staff");
                } catch (UserError e) {
                    req.setAttribute("error", e.getMessage());
                    req.setAttribute("form", form);
                    render(req, resp, "hod-staff-new");
                }
            }
            default -> resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }
}
