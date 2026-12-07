package facultyportal.web;

import facultyportal.security.CurrentUser;
import facultyportal.service.LeaveService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** The start page: what is waiting for this person. */
@WebServlet("")
public final class HomeServlet extends Page {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CurrentUser user = user(req);
        LeaveService leave = app().leave();
        req.setAttribute("balances", leave.balances(user));
        req.setAttribute("myOpen", leave.myRequests(user).stream().filter(v -> v.request().isPending()).count());
        req.setAttribute("coverOpen", leave.coverRequests(user).stream().filter(LeaveService.CoverRequest::isOpen).count());
        if (user.isHod()) {
            req.setAttribute("hodReady", leave.hodQueue(user).ready().size());
        }
        if (user.isTeaching()) {
            req.setAttribute("openTerm", app().preferences().openTerm(user.departmentId()));
        }
        render(req, resp, "home");
    }
}
