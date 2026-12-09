package com.kordehospital;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/AdminLoginServlet")
public class AdminLoginServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || password == null ||
                username.trim().isEmpty() || password.isEmpty()) {

            showLoginError(response);
            return;
        }

        String passwordHash;

        try {

            passwordHash = getSHA256(password);

        } catch (Exception e) {

            e.printStackTrace();
            showLoginError(response);
            return;
        }

        String sql = "SELECT username FROM admin_users "
                + "WHERE username = ? AND password_hash = ?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, username.trim());
            ps.setString(2, passwordHash);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    request.getSession().setAttribute(
                            "admin",
                            "loggedin"
                    );

                    request.getSession().setAttribute(
                            "adminUsername",
                            rs.getString("username")
                    );

                    response.sendRedirect("AdminDashboardServlet");

                } else {

                    showLoginError(response);
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.setContentType("text/html;charset=UTF-8");

            response.getWriter().println(
                    "<h2>Unable to connect to database.</h2>"
            );

            response.getWriter().println(
                    "<a href='admin-login.html'>Try Again</a>"
            );
        }
    }


    private String getSHA256(String password) throws Exception {

        MessageDigest md = MessageDigest.getInstance("SHA-256");

        byte[] hash = md.digest(
                password.getBytes(StandardCharsets.UTF_8)
        );

        StringBuilder hexString = new StringBuilder();

        for (byte b : hash) {

            String hex = Integer.toHexString(0xff & b);

            if (hex.length() == 1) {
                hexString.append('0');
            }

            hexString.append(hex);
        }

        return hexString.toString();
    }


    private void showLoginError(HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        response.getWriter().println("<!DOCTYPE html>");
        response.getWriter().println("<html>");
        response.getWriter().println("<head>");
        response.getWriter().println("<title>Login Failed</title>");

        response.getWriter().println(
                "<style>"
                + "body{font-family:Arial;text-align:center;padding:80px;}"
                + "h2{color:#b00020;}"
                + "a{color:#075b75;text-decoration:none;font-weight:bold;}"
                + "</style>"
        );

        response.getWriter().println("</head>");
        response.getWriter().println("<body>");

        response.getWriter().println(
                "<h2>Invalid username or password</h2>"
        );

        response.getWriter().println(
                "<a href='admin-login.html'>Try Again</a>"
        );

        response.getWriter().println("</body>");
        response.getWriter().println("</html>");
    }
}