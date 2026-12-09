package com.kordehospital;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter(urlPatterns = {
        "/patient-entry.html",
        "/admin-appointments.html",
        "/PatientEntryServlet",
        "/PatientListServlet",
        "/PatientViewServlet",
        "/PatientEditServlet",
        "/PatientPrintServlet",
        "/PatientDeleteServlet",
        "/PatientAppointmentHistoryServlet",
        "/AdminDashboardServlet",
        "/AdminAppointmentsServlet",
        "/AdminContentServlet",
        "/AppointmentListServlet",
        "/AppointmentDeleteServlet",
        "/UpdateAppointmentStatusServlet",
        "/MedicalVisitEntryServlet",
        "/MedicalVisitListServlet",
        "/MedicalVisitHistoryServlet",
        "/MedicalVisitEditServlet",
        "/MedicalVisitDeleteServlet",
        "/MedicalVisitPrintServlet"
})
public class AdminAuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("admin") == null) {
            res.sendRedirect("admin-login.html");
            return;
        }

        // Prevent browsers from caching protected admin/patient pages after logout
        res.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        chain.doFilter(request, response);
    }
}
