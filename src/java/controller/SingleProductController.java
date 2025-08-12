package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.Product;
import hibernate.HibernateUtil;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "SingleProductController", urlPatterns = {"/SingleProductController"})
public class SingleProductController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String productIdStr = request.getParameter("productId");
        JsonObject responseObj = new JsonObject();
        responseObj.addProperty("status", Boolean.FALSE);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Gson gson = new Gson();

        if (productIdStr == null || productIdStr.trim().isEmpty()) {
            responseObj.addProperty("message", "Missing or invalid productId parameter");
            response.getWriter().write(gson.toJson(responseObj));
            return;
        }

        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            int productId = Integer.parseInt(productIdStr);
            Product product = (Product) session.get(Product.class, productId);
            if (product == null) {
                responseObj.addProperty("message", "Product not found with id: " + productId);
            } else {
                responseObj.addProperty("status", true);
                responseObj.addProperty("message", "Product retrieved successfully");
                responseObj.add("product", gson.toJsonTree(product));
            }
        } catch (NumberFormatException nfe) {
            responseObj.addProperty("message", "Invalid productId format");
        } catch (Exception e) {
            e.printStackTrace();
            responseObj.addProperty("message", "Error occurred: " + e.getMessage());
        } finally {
            session.close();
        }

        response.getWriter().write(gson.toJson(responseObj));
    }

}
