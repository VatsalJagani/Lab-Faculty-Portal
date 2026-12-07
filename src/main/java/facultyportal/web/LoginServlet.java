package facultyportal.web;

import facultyportal.security.Csrf;
import facultyportal.security.CurrentUser;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;
import java.util.logging.Logger;

@WebServlet("/login")
public final class LoginServlet extends Page {
    private static final Logger LOG = Logger.getLogger(LoginServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (user(req) != null) {
            redirect(req, resp, "/");
            return;
        }
        render(req, resp, "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String userName = req.getParameter("username");
        String address = req.getRemoteAddr();
        if (app().throttle().isLocked(userName, address)) {
            req.setAttribute("error", "Too many wrong passwords. Wait 15 minutes, or ask your head of department to reset it.");
            req.setAttribute("username", userName);
            render(req, resp, "login");
            return;
        }
        Optional<CurrentUser> user = app().accounts().signIn(userName, req.getParameter("password"));
        if (user.isEmpty()) {
            app().throttle().failed(userName, address);
            LOG.info(() -> "Failed sign-in from " + address);
            req.setAttribute("error", "That user name and password don't match.");
            req.setAttribute("username", userName);
            render(req, resp, "login");
            return;
        }
        app().throttle().succeeded(userName, address);
        req.changeSessionId();
        HttpSession session = req.getSession();
        session.removeAttribute(Csrf.ATTRIBUTE);
        session.setAttribute(CurrentUser.ATTRIBUTE, user.get());
        redirect(req, resp, "/");
    }
}
