package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.Category;
import hibernate.HibernateUtil;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Projections;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@WebServlet(name = "CategoryController", urlPatterns = {"/CategoryController"})
public class CategoryController extends HttpServlet {

    private Gson gson = new Gson();

    // Utility method to parse JSON from request body
    private JsonObject getJsonRequest(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return JsonParser.parseString(sb.toString()).getAsJsonObject();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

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
            // Use defaults if parsing fails
        }

        JsonObject responseObj = new JsonObject();

        Session ses = HibernateUtil.getSessionFactory().openSession();
        try {
            Criteria criteria = ses.createCriteria(Category.class);

            // Total count for pagination info
            criteria.setProjection(Projections.rowCount());
            Long totalCount = (Long) criteria.uniqueResult();
            criteria.setProjection(null);
            criteria.setResultTransformer(Criteria.DISTINCT_ROOT_ENTITY);

            // Pagination info
            int start = (page - 1) * size;

            // Rebuild criteria for actual data with ordering
            criteria = ses.createCriteria(Category.class);
            criteria.addOrder(Order.asc("name"));
            criteria.setFirstResult(start);
            criteria.setMaxResults(size);

            List<Category> categoryList = criteria.list();

            responseObj.addProperty("status", true);
            responseObj.addProperty("page", page);
            responseObj.addProperty("size", size);
            responseObj.addProperty("totalCount", totalCount);
            responseObj.add("categoryList", gson.toJsonTree(categoryList));

            response.setContentType("application/json");
            response.getWriter().write(gson.toJson(responseObj));

        } catch (Exception e) {
            responseObj.addProperty("status", false);
            responseObj.addProperty("message", e.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(gson.toJson(responseObj));
        } finally {
            ses.close();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Insert new category
        JsonObject responseObj = new JsonObject();
        Session ses = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            JsonObject jsonRequest = getJsonRequest(request);

            String name = jsonRequest.has("name") ? jsonRequest.get("name").getAsString().trim() : null;
            String description = jsonRequest.has("description") ? jsonRequest.get("description").getAsString().trim() : null;

            if (name == null || name.isEmpty()) {
                responseObj.addProperty("status", false);
                responseObj.addProperty("message", "Category name is required");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseObj));
                return;
            }

            // Validate name length
            if (name.length() > 15) {
                responseObj.addProperty("status", false);
                responseObj.addProperty("message", "Category name must be 15 characters or fewer");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseObj));
                return;
            }

            tx = ses.beginTransaction();

            Category category = new Category();
            category.setName(name);
            category.setDescription(description);
            category.setCreated_at(new Date());

            ses.save(category);
            tx.commit();

            responseObj.addProperty("status", true);
            responseObj.addProperty("message", "Category created successfully");
            responseObj.add("category", gson.toJsonTree(category));
            response.setContentType("application/json");
            response.getWriter().write(gson.toJson(responseObj));

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            responseObj.addProperty("status", false);
            responseObj.addProperty("message", e.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(gson.toJson(responseObj));
        } finally {
            ses.close();
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Update category
        JsonObject responseObj = new JsonObject();
        Session ses = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            JsonObject jsonRequest = getJsonRequest(request);

            if (!jsonRequest.has("id")) {
                responseObj.addProperty("status", false);
                responseObj.addProperty("message", "Category ID is required for update");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseObj));
                return;
            }

            int id = jsonRequest.get("id").getAsInt();
            String name = jsonRequest.has("name") ? jsonRequest.get("name").getAsString().trim() : null;
            String description = jsonRequest.has("description") ? jsonRequest.get("description").getAsString().trim() : null;

            if (name == null || name.isEmpty()) {
                responseObj.addProperty("status", false);
                responseObj.addProperty("message", "Category name is required");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseObj));
                return;
            }

            if (name.length() > 15) {
                responseObj.addProperty("status", false);
                responseObj.addProperty("message", "Category name must be 15 characters or fewer");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseObj));
                return;
            }

            tx = ses.beginTransaction();

            Category category = (Category) ses.get(Category.class, id);
            if (category == null) {
                responseObj.addProperty("status", false);
                responseObj.addProperty("message", "Category not found");
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write(gson.toJson(responseObj));
                return;
            }

            category.setName(name);
            category.setDescription(description);
            // Not modifying created_at on update

            ses.update(category);
            tx.commit();

            responseObj.addProperty("status", true);
            responseObj.addProperty("message", "Category updated successfully");
            responseObj.add("category", gson.toJsonTree(category));
            response.setContentType("application/json");
            response.getWriter().write(gson.toJson(responseObj));

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            responseObj.addProperty("status", false);
            responseObj.addProperty("message", e.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(gson.toJson(responseObj));
        } finally {
            ses.close();
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Optional: Delete category by ID
        JsonObject responseObj = new JsonObject();
        Session ses = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            JsonObject jsonRequest = getJsonRequest(request);

            if (!jsonRequest.has("id")) {
                responseObj.addProperty("status", false);
                responseObj.addProperty("message", "Category ID is required for deletion");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(responseObj));
                return;
            }

            int id = jsonRequest.get("id").getAsInt();

            tx = ses.beginTransaction();

            Category category = (Category) ses.get(Category.class, id);
            if (category == null) {
                responseObj.addProperty("status", false);
                responseObj.addProperty("message", "Category not found");
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write(gson.toJson(responseObj));
                return;
            }

            ses.delete(category);
            tx.commit();

            responseObj.addProperty("status", true);
            responseObj.addProperty("message", "Category deleted successfully");
            response.setContentType("application/json");
            response.getWriter().write(gson.toJson(responseObj));

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            responseObj.addProperty("status", false);
            responseObj.addProperty("message", e.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(gson.toJson(responseObj));
        } finally {
            ses.close();
        }
    }
}
