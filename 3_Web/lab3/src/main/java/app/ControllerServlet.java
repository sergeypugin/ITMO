package app;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public final class ControllerServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        noCache(response);
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        noCache(response);
        if (!hasPointParameters(request)) {
            showForm(request, response);
            return;
        }

        RequestDispatcher areaCheck = getServletContext().getNamedDispatcher("AreaCheckServlet");
        if (areaCheck == null) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "AreaCheckServlet не настроен");
            return;
        }
        areaCheck.forward(request, response);
    }

    private boolean hasPointParameters(HttpServletRequest request) {
        return request.getParameter("x") != null
                || request.getParameter("y") != null
                || request.getParameter("r") != null;
    }

    private void noCache(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(request, response);
    }
}
