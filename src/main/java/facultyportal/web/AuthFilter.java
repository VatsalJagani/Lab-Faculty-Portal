package facultyportal.web;

import facultyportal.model.Role;
import facultyportal.security.Csrf;
import facultyportal.security.CurrentUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Lets a request through only when the person may see it, and checks the form token on every POST.
 *
 * <p>The decision uses the servlet path the container resolved, never the raw URL, so tricks
 * such as {@code /hod;login} or {@code /HOD} can't skip a check.
 */
public final class AuthFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        String path = req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());
        boolean isPublic = path.equals("/login") || path.startsWith("/assets/") || path.equals("/favicon.svg");

        if ("POST".equalsIgnoreCase(req.getMethod()) && !Csrf.valid(req)) {
            HttpSession session = req.getSession();
            session.setAttribute(Flash.ATTRIBUTE, new Flash("error",
                    "That page was open too long. Please try again.", null));
            resp.sendRedirect(req.getContextPath() + (user(req) == null ? "/login" : "/"));
            return;
        }
        if (isPublic) {
            chain.doFilter(req, resp);
            return;
        }
        CurrentUser user = user(req);
        if (user == null) {
            if ("GET".equalsIgnoreCase(req.getMethod())) {
                resp.sendRedirect(req.getContextPath() + "/login");
            } else {
                resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            }
            return;
        }
        if (!allowed(user, path)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(req, resp);
    }

    static boolean allowed(CurrentUser user, String path) {
        if (under(path, "/hod")) {
            return user.role() == Role.HOD;
        }
        if (under(path, "/coordinator")) {
            return user.role() == Role.COORDINATOR;
        }
        if (under(path, "/subjects")) {
            return user.isTeaching();
        }
        return true;
    }

    private static boolean under(String path, String prefix) {
        return path.equals(prefix) || path.startsWith(prefix + "/");
    }

    private static CurrentUser user(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (CurrentUser) session.getAttribute(CurrentUser.ATTRIBUTE);
    }
}
