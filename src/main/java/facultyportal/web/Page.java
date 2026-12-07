package facultyportal.web;

import facultyportal.security.CurrentUser;
import facultyportal.service.UserError;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Shared helpers for the servlets: who is signed in, showing a page, and post/redirect/get. */
public abstract class Page extends HttpServlet {

    protected App app() {
        return App.from(getServletContext());
    }

    protected static CurrentUser user(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (CurrentUser) session.getAttribute(CurrentUser.ATTRIBUTE);
    }

    protected static void render(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }

    protected static void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    protected static void flash(HttpServletRequest req, String kind, String text) {
        req.getSession().setAttribute(Flash.ATTRIBUTE, new Flash(kind, text, null));
    }

    protected static void flashSecret(HttpServletRequest req, String text, String secret) {
        req.getSession().setAttribute(Flash.ATTRIBUTE, new Flash("secret", text, secret));
    }

    /** Runs a change, then redirects with a message: the result on success, the problem on a {@link UserError}. */
    protected static void act(HttpServletRequest req, HttpServletResponse resp, String back, String done, Action action)
            throws IOException {
        try {
            action.run();
            if (done != null) {
                flash(req, "ok", done);
            }
        } catch (UserError e) {
            flash(req, "error", e.getMessage());
        }
        redirect(req, resp, back);
    }

    @FunctionalInterface
    protected interface Action {
        void run();
    }
}
