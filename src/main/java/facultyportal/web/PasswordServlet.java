package facultyportal.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/account/password")
public final class PasswordServlet extends Page {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        render(req, resp, "password");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            app().accounts().changePassword(user(req), req.getParameter("current"), req.getParameter("next"),
                    req.getParameter("repeat"));
            flash(req, "ok", "Your password is changed.");
            redirect(req, resp, "/");
        } catch (facultyportal.service.UserError e) {
            flash(req, "error", e.getMessage());
            redirect(req, resp, "/account/password");
        }
    }
}
