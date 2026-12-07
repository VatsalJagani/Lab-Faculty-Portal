package facultyportal.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Classes colleagues have asked me to take while they are on leave. */
@WebServlet(urlPatterns = {"/cover", "/cover/answer"})
public final class CoverServlet extends Page {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!"/cover".equals(req.getServletPath())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        req.setAttribute("requests", app().leave().coverRequests(user(req)));
        render(req, resp, "cover");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!"/cover/answer".equals(req.getServletPath())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        boolean accept = "accept".equals(req.getParameter("answer"));
        act(req, resp, "/cover", accept ? "You're taking that class." : "Declined. Your colleague will ask someone else.",
                () -> app().leave().answerCover(user(req), req.getParameter("slot"), accept));
    }
}
