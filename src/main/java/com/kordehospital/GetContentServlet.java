package com.kordehospital;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/GetContentServlet")
public class GetContentServlet extends HttpServlet {

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String type = request.getParameter("type");
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        PrintWriter out = response.getWriter();

        StringBuilder json = new StringBuilder("[");

        try (Connection con = DBConnection.getConnection()) {
            if ("services".equalsIgnoreCase(type)) {
                String sql = "SELECT id, title, subtitle, icon, description, badge, status FROM hospital_services WHERE status = 'Active' ORDER BY id ASC";
                try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                    boolean first = true;
                    while (rs.next()) {
                        if (!first) json.append(",");
                        first = false;
                        json.append("{")
                            .append("\"id\":").append(rs.getInt("id")).append(",")
                            .append("\"title\":\"").append(escapeJson(rs.getString("title"))).append("\",")
                            .append("\"subtitle\":\"").append(escapeJson(rs.getString("subtitle"))).append("\",")
                            .append("\"icon\":\"").append(escapeJson(rs.getString("icon"))).append("\",")
                            .append("\"description\":\"").append(escapeJson(rs.getString("description"))).append("\",")
                            .append("\"badge\":\"").append(escapeJson(rs.getString("badge"))).append("\"")
                            .append("}");
                    }
                }
            } else if ("gallery".equalsIgnoreCase(type)) {
                String sql = "SELECT id, title, image_url, category, caption FROM hospital_gallery ORDER BY id DESC";
                try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                    boolean first = true;
                    while (rs.next()) {
                        if (!first) json.append(",");
                        first = false;
                        json.append("{")
                            .append("\"id\":").append(rs.getInt("id")).append(",")
                            .append("\"title\":\"").append(escapeJson(rs.getString("title"))).append("\",")
                            .append("\"image_url\":\"").append(escapeJson(rs.getString("image_url"))).append("\",")
                            .append("\"category\":\"").append(escapeJson(rs.getString("category"))).append("\",")
                            .append("\"caption\":\"").append(escapeJson(rs.getString("caption"))).append("\"")
                            .append("}");
                    }
                }
            } else {
                // Default: blogs
                String sql = "SELECT id, title, author, category, read_time, excerpt, content, image_url, created_at FROM hospital_blogs WHERE status = 'Published' ORDER BY id DESC";
                try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                    boolean first = true;
                    while (rs.next()) {
                        if (!first) json.append(",");
                        first = false;
                        json.append("{")
                            .append("\"id\":").append(rs.getInt("id")).append(",")
                            .append("\"title\":\"").append(escapeJson(rs.getString("title"))).append("\",")
                            .append("\"author\":\"").append(escapeJson(rs.getString("author"))).append("\",")
                            .append("\"category\":\"").append(escapeJson(rs.getString("category"))).append("\",")
                            .append("\"read_time\":\"").append(escapeJson(rs.getString("read_time"))).append("\",")
                            .append("\"excerpt\":\"").append(escapeJson(rs.getString("excerpt"))).append("\",")
                            .append("\"content\":\"").append(escapeJson(rs.getString("content"))).append("\",")
                            .append("\"image_url\":\"").append(escapeJson(rs.getString("image_url"))).append("\",")
                            .append("\"created_at\":\"").append(rs.getTimestamp("created_at")).append("\"")
                            .append("}");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        json.append("]");
        out.print(json.toString());
    }
}
