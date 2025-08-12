/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.Product;
import entity.ProductHasColor;
import hibernate.HibernateUtil;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author senad
 */
@WebServlet(name = "Test", urlPatterns = {"/Test"})
public class Test extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseObj = new JsonObject();
        responseObj.addProperty("status", Boolean.FALSE);
        Session ses = null;

        // Get pagination parameters
        String pageParam = request.getParameter("page");
        String sizeParam = request.getParameter("size");

        int page = 1;
        int size = 10;

        // Parse page number
        if (pageParam != null && !pageParam.isEmpty()) {
            try {
                page = Integer.parseInt(pageParam);
                if (page < 1) {
                    page = 1;
                }
            } catch (NumberFormatException e) {
                page = 1;
            }
        }

        // Parse page size
        if (sizeParam != null && !sizeParam.isEmpty()) {
            try {
                size = Integer.parseInt(sizeParam);
                if (size < 1) {
                    size = 10;
                }
                if (size > 50) {
                    size = 50; // max 50 items per page
                }
            } catch (NumberFormatException e) {
                size = 10;
            }
        }

        int offset = (page - 1) * size;

        try {
            ses = HibernateUtil.getSessionFactory().openSession();

            // Get total count first
            Criteria countCriteria = ses.createCriteria(Product.class, "product");
            countCriteria.createAlias("product.status", "statusAlias");
            countCriteria.add(Restrictions.eq("statusAlias.name", "Active"));
            countCriteria.setProjection(Projections.rowCount());
            Long totalCount = (Long) countCriteria.uniqueResult();

            // Fetch products with pagination
            Criteria cc1 = ses.createCriteria(Product.class, "product");
            cc1.createAlias("product.status", "statusAlias");
            cc1.add(Restrictions.eq("statusAlias.name", "Active"));
            cc1.setFirstResult(offset);
            cc1.setMaxResults(size);
            cc1.addOrder(Order.asc("product.id"));
            List<Product> productList = cc1.list();

            // Fetch product-color associations
            Criteria cc2 = ses.createCriteria(ProductHasColor.class);
            List<ProductHasColor> productColorList = cc2.list();

            // Calculate pagination info
            int totalPages = (int) Math.ceil((double) totalCount / size);
            boolean hasNext = page < totalPages;
            boolean hasPrevious = page > 1;

            responseObj.addProperty("status", Boolean.TRUE);
            responseObj.addProperty("message", "Products loading successful");
            responseObj.add("productList", gson.toJsonTree(productList));
            responseObj.add("productColorList", gson.toJsonTree(productColorList));

            // Add pagination info
            JsonObject paginationInfo = new JsonObject();
            paginationInfo.addProperty("currentPage", page);
            paginationInfo.addProperty("pageSize", size);
            paginationInfo.addProperty("totalItems", totalCount);
            paginationInfo.addProperty("totalPages", totalPages);
            paginationInfo.addProperty("hasNext", hasNext);
            paginationInfo.addProperty("hasPrevious", hasPrevious);
            responseObj.add("pagination", paginationInfo);

        } catch (Exception e) {
            e.printStackTrace();
            responseObj.addProperty("message", "Error occurred: " + e.getMessage());
        } finally {
            if (ses != null) {
                ses.close();
            }
        }

        response.getWriter().write(gson.toJson(responseObj));
    }

}
