package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.User;
import hibernate.HibernateUtil;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "UserController", urlPatterns = {"/UserController"})
public class UserController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        response.setContentType("application/json");
        Session ses = null;

        try {
            ses = HibernateUtil.getSessionFactory().openSession();
            ses.beginTransaction();

            String idParam = request.getParameter("id");
            if (idParam != null && !idParam.isEmpty()) {
                // Retrieve specific user by ID
                int userId = Integer.parseInt(idParam);
                User user = (User) ses.get(User.class, userId);
                if (user != null) {
                    responseObject.addProperty("status", true);
                    responseObject.add("user", gson.toJsonTree(user));
                } else {
                    responseObject.addProperty("status", false);
                    responseObject.addProperty("message", "User not found with id: " + userId);
                }
            } else {
                // Paginated list of users
                int page = 1;
                int size = 10;
                try {
                    if (request.getParameter("page") != null) {
                        page = Integer.parseInt(request.getParameter("page"));
                    }
                    if (request.getParameter("size") != null) {
                        size = Integer.parseInt(request.getParameter("size"));
                    }
                } catch (NumberFormatException e) {
                    // Use defaults
                }
                if (page < 1) page = 1;
                if (size < 1) size = 10;

                Criteria criteria = ses.createCriteria(User.class);
                criteria.addOrder(Order.asc("id")); // Optional: sort by id ascending

                // Get total count
                criteria.setProjection(Projections.rowCount());
                long total = (Long) criteria.uniqueResult();

                // Reset for list
                criteria.setProjection(null);
                criteria.setResultTransformer(Criteria.ROOT_ENTITY);
                criteria.setFirstResult((page - 1) * size);
                criteria.setMaxResults(size);

                @SuppressWarnings("unchecked")
                List<User> users = criteria.list();

                responseObject.addProperty("status", true);
                responseObject.add("users", gson.toJsonTree(users));
                responseObject.addProperty("total", total);
                responseObject.addProperty("page", page);
                responseObject.addProperty("size", size);
            }

            ses.getTransaction().commit();

        } catch (Exception e) {
            if (ses != null && ses.getTransaction().isActive()) {
                ses.getTransaction().rollback();
            }
            e.printStackTrace();
            responseObject.addProperty("status", false);
            responseObject.addProperty("message", "Server error occurred, try again later");
        } finally {
            if (ses != null) {
                ses.close();
            }
        }

        response.getWriter().write(gson.toJson(responseObject));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        response.setContentType("application/json");
        Session ses = null;

        try {
            // Parse JSON payload from request body
            JsonObject fromJson = gson.fromJson(request.getReader(), JsonObject.class);

            // Validate required fields
            if (!fromJson.has("fname") || fromJson.get("fname").getAsString().isEmpty()) {
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", "First name is required");
                response.getWriter().write(gson.toJson(responseObject));
                return;
            }
            if (!fromJson.has("lname") || fromJson.get("lname").getAsString().isEmpty()) {
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", "Last name is required");
                response.getWriter().write(gson.toJson(responseObject));
                return;
            }
            if (!fromJson.has("email") || fromJson.get("email").getAsString().isEmpty()) {
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", "Email is required");
                response.getWriter().write(gson.toJson(responseObject));
                return;
            }
            if (!fromJson.has("password") || fromJson.get("password").getAsString().isEmpty()) {
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", "Password is required");
                response.getWriter().write(gson.toJson(responseObject));
                return;
            }
            if (!fromJson.has("verified_status") || fromJson.get("verified_status").getAsString().isEmpty()) {
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", "Verified status is required");
                response.getWriter().write(gson.toJson(responseObject));
                return;
            }

            String fname = fromJson.get("fname").getAsString();
            String lname = fromJson.get("lname").getAsString();
            String email = fromJson.get("email").getAsString();
            String password = fromJson.get("password").getAsString();
            String verified_status = fromJson.get("verified_status").getAsString();

            if (!Util.isEmailValid(email)) {
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", "Invalid email format");
                response.getWriter().write(gson.toJson(responseObject));
                return;
            }
            if (!Util.isPasswordValid(password)) {
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", "Invalid password format");
                response.getWriter().write(gson.toJson(responseObject));
                return;
            }

            ses = HibernateUtil.getSessionFactory().openSession();
            ses.beginTransaction();

            // Check if email is unique
            Criteria cc = ses.createCriteria(User.class);
            cc.add(Restrictions.eq("email", email));
            if (cc.uniqueResult() != null) {
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", "Email already in use");
                ses.getTransaction().rollback();
                response.getWriter().write(gson.toJson(responseObject));
                return;
            }

            User user = new User();
            user.setFname(fname);
            user.setLname(lname);
            user.setEmail(email);
            user.setPassword(password);
            user.setVerified_status(verified_status);
            user.setCreated_at(new Date());

            ses.save(user);
            ses.getTransaction().commit();

            responseObject.addProperty("status", true);
            responseObject.addProperty("message", "User created successfully");
            responseObject.add("user", gson.toJsonTree(user));
        } catch (Exception e) {
            if (ses != null && ses.getTransaction().isActive()) {
                ses.getTransaction().rollback();
            }
            e.printStackTrace();
            responseObject.addProperty("status", false);
            responseObject.addProperty("message", "Server error occurred, try again later");
        } finally {
            if (ses != null) {
                ses.close();
            }
        }

        response.getWriter().write(gson.toJson(responseObject));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        response.setContentType("application/json");
        Session ses = null;

        try {
            // Parse JSON payload from request body
            JsonObject fromJson = gson.fromJson(request.getReader(), JsonObject.class);

            // Required fields for update: must include user ID
            if (fromJson.get("id") == null) {
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", "User ID is required for update");
                response.getWriter().write(gson.toJson(responseObject));
                return;
            }

            int userId = fromJson.get("id").getAsInt();

            ses = HibernateUtil.getSessionFactory().openSession();
            ses.beginTransaction();

            // Fetch existing user
            User user = (User) ses.get(User.class, userId);
            if (user == null) {
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", "User not found with id: " + userId);
                ses.getTransaction().commit();
                response.getWriter().write(gson.toJson(responseObject));
                return;
            }

            // Update fields if they exist in request
            if (fromJson.has("fname")) {
                String fname = fromJson.get("fname").getAsString();
                if (!fname.isEmpty()) {
                    user.setFname(fname);
                }
            }

            if (fromJson.has("lname")) {
                String lname = fromJson.get("lname").getAsString();
                if (!lname.isEmpty()) {
                    user.setLname(lname);
                }
            }

            if (fromJson.has("email")) {
                String email = fromJson.get("email").getAsString();
                if (!email.isEmpty() && Util.isEmailValid(email)) {
                    // Check if email is already taken by another user
                    Criteria cc = ses.createCriteria(User.class);
                    cc.add(Restrictions.eq("email", email));
                    cc.add(Restrictions.ne("id", userId)); // exclude current user
                    if (cc.uniqueResult() == null) {
                        user.setEmail(email);
                    } else {
                        responseObject.addProperty("status", false);
                        responseObject.addProperty("message", "Email already used by another user");
                        ses.getTransaction().rollback();
                        response.getWriter().write(gson.toJson(responseObject));
                        return;
                    }
                } else {
                    responseObject.addProperty("status", false);
                    responseObject.addProperty("message", "Invalid email format");
                    ses.getTransaction().rollback();
                    response.getWriter().write(gson.toJson(responseObject));
                    return;
                }
            }

            if (fromJson.has("password")) {
                String password = fromJson.get("password").getAsString();
                if (!password.isEmpty() && Util.isPasswordValid(password)) {
                    user.setPassword(password);
                } else {
                    responseObject.addProperty("status", false);
                    responseObject.addProperty("message", "Invalid password format");
                    ses.getTransaction().rollback();
                    response.getWriter().write(gson.toJson(responseObject));
                    return;
                }
            }

            if (fromJson.has("verified_status")) {
                String verified_status = fromJson.get("verified_status").getAsString();
                if (!verified_status.isEmpty()) {
                    user.setVerified_status(verified_status);
                }
            }

            // Save changes
            ses.update(user);
            ses.getTransaction().commit();

            responseObject.addProperty("status", true);
            responseObject.addProperty("message", "User updated successfully");
            responseObject.add("user", gson.toJsonTree(user));
        } catch (Exception e) {
            if (ses != null && ses.getTransaction().isActive()) {
                ses.getTransaction().rollback();
            }
            e.printStackTrace();
            responseObject.addProperty("status", false);
            responseObject.addProperty("message", "Server error occurred, try again later");
        } finally {
            if (ses != null) {
                ses.close();
            }
        }

        response.getWriter().write(gson.toJson(responseObject));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        response.setContentType("application/json");
        Session ses = null;

        try {
            String idParam = request.getParameter("id");
            if (idParam == null || idParam.isEmpty()) {
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", "User ID is required for deletion");
                response.getWriter().write(gson.toJson(responseObject));
                return;
            }

            int userId = Integer.parseInt(idParam);

            ses = HibernateUtil.getSessionFactory().openSession();
            ses.beginTransaction();

            User user = (User) ses.get(User.class, userId);
            if (user == null) {
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", "User not found with id: " + userId);
                ses.getTransaction().commit();
                response.getWriter().write(gson.toJson(responseObject));
                return;
            }

            ses.delete(user);
            ses.getTransaction().commit();

            responseObject.addProperty("status", true);
            responseObject.addProperty("message", "User deleted successfully");
        } catch (Exception e) {
            if (ses != null && ses.getTransaction().isActive()) {
                ses.getTransaction().rollback();
            }
            e.printStackTrace();
            responseObject.addProperty("status", false);
            responseObject.addProperty("message", "Server error occurred, try again later");
        } finally {
            if (ses != null) {
                ses.close();
            }
        }

        response.getWriter().write(gson.toJson(responseObject));
    }
}