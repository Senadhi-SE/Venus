package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.Category;
import entity.Color;
import entity.Product;
import entity.ProductHasColor;
import entity.Status;
import hibernate.HibernateUtil;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

@MultipartConfig
@WebServlet(name = "ProductController", urlPatterns = {"/ProductController"})
public class ProductController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Session ses = HibernateUtil.getSessionFactory().openSession();
        Gson gson = new Gson();
        JsonObject responseObj = new JsonObject();
        responseObj.addProperty("status", false);
        Transaction tx = null;

        try {
            // Start transaction
            tx = ses.beginTransaction();

            // Get text parameters
            String pname = request.getParameter("pname");
            String description = request.getParameter("description");
            String price = request.getParameter("price");
            String qty = request.getParameter("qty");
            String categoryID = request.getParameter("category");

            // Validate required parameters
            if (pname == null || pname.isEmpty() || description == null || price == null || qty == null || categoryID == null) {
                responseObj.addProperty("message", "Missing required parameters");
                response.getWriter().write(gson.toJson(responseObj));
                return;
            }

//            // Get and parse colors
//            String chosenColorsJson = request.getParameter("chosenColors");
//            List<String> chosenColors = gson.fromJson(chosenColorsJson, List.class);
//            if (chosenColors == null || chosenColors.isEmpty()) {
//                responseObj.addProperty("message", "At least one color must be selected");
//                response.getWriter().write(gson.toJson(responseObj));
//                return;
//            }
            // Load category and status
            Category categoryObj = (Category) ses.get(Category.class, Integer.parseInt(categoryID));
            Status statusObj = (Status) ses.get(Status.class, 1); // active status
            if (categoryObj == null || statusObj == null) {
                responseObj.addProperty("message", "Invalid category or status");
                response.getWriter().write(gson.toJson(responseObj));
                return;
            }

            // Create and populate Product entity
            Product newProduct = new Product();
            newProduct.setCategory(categoryObj);
            newProduct.setName(pname);
            newProduct.setTitle(pname);
            newProduct.setDescription(description);
            newProduct.setPrice(Double.parseDouble(price));
            newProduct.setQty(Integer.parseInt(qty));
            newProduct.setStatus(statusObj);
            newProduct.setCreated_at(new Date());

            // Save Product to get generated ID
            ses.save(newProduct);

            // Get application root path and create product folder with product ID
            String appPath = getServletContext().getRealPath("");
            String newPath = appPath.replace("build\\web", "web\\product-images");
            File productImagesFolder = new File(newPath, String.valueOf(newProduct.getId()));
            if (!productImagesFolder.exists()) {
                boolean created = productImagesFolder.mkdirs();
                if (!created) {
                    throw new IOException("Failed to create directory: " + productImagesFolder.getPath());
                }
            }

            // Process images
            for (int i = 1; i <= 3; i++) {
                String paramName = "image" + i;
                Part imagePart = request.getPart(paramName);
                if (imagePart != null && imagePart.getSize() > 0) {
                    String fileName = "image" + i + getFileExtension(imagePart);
                    File file = new File(productImagesFolder, fileName);
                    Files.copy(imagePart.getInputStream(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
            }

            // Commit transaction
            tx.commit();
            responseObj.addProperty("status", true);
            responseObj.addProperty("message", "Successfully created product with ID: " + newProduct.getId());
            responseObj.add("product", gson.toJsonTree(newProduct));

        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            e.printStackTrace();
            responseObj.addProperty("message", "Error occurred: " + e.getMessage());
        } finally {
            if (ses != null) {
                ses.close();
            }
        }

        response.getWriter().write(gson.toJson(responseObj));
    }

    private String getFileExtension(Part part) {
        String fileName = part.getSubmittedFileName();
        if (fileName != null && fileName.contains(".")) {
            return fileName.substring(fileName.lastIndexOf("."));
        }
        return ".jpg";
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObj = new JsonObject();
        responseObj.addProperty("status", false);
        Session ses = null;

        try {
            ses = HibernateUtil.getSessionFactory().openSession();

            String productIdParam = request.getParameter("productId");
            if (productIdParam != null) {
                // Fetch single product by ID
                int productId = Integer.parseInt(productIdParam);
                Product product = (Product) ses.get(Product.class, productId);
                if (product != null && product.getStatus() != null && "Active".equalsIgnoreCase(product.getStatus().getName())) {
                    responseObj.addProperty("status", true);
                    responseObj.add("product", gson.toJsonTree(product));
                } else {
                    responseObj.addProperty("message", "Product not found or inactive");
                }
            } else {
                // Pagination params with defaults
                int page = 1;
                int limit = 8;
                try {
                    if (request.getParameter("page") != null) {
                        page = Integer.parseInt(request.getParameter("page"));
                    }
                    if (page < 1) {
                        page = 1;
                    }
                    if (request.getParameter("limit") != null) {
                        limit = Integer.parseInt(request.getParameter("limit"));
                    }
                    if (limit < 1) {
                        limit = 8;
                    }
                } catch (NumberFormatException ignored) {
                }

                // Get total count of active products
                Criteria countCriteria = ses.createCriteria(Product.class, "product");
                countCriteria.createAlias("product.status", "statusAlias");
                countCriteria.add(Restrictions.eq("statusAlias.name", "Active"));
                countCriteria.setProjection(org.hibernate.criterion.Projections.rowCount());
                Long totalProductsLong = (Long) countCriteria.uniqueResult();
                int totalProducts = totalProductsLong != null ? totalProductsLong.intValue() : 0;

                // Fetch paginated active products
                Criteria productCriteria = ses.createCriteria(Product.class, "product");
                productCriteria.createAlias("product.status", "statusAlias");
                productCriteria.add(Restrictions.eq("statusAlias.name", "Active"));
                productCriteria.setFirstResult((page - 1) * limit);
                productCriteria.setMaxResults(limit);
                List<Product> productList = productCriteria.list();

                responseObj.addProperty("status", true);
                responseObj.addProperty("message", "Products loading successful");
                responseObj.addProperty("totalProducts", totalProducts);
                responseObj.add("productList", gson.toJsonTree(productList));
            }
        } catch (Exception e) {
            e.printStackTrace();
            responseObj.addProperty("message", "Error occurred: " + e.getMessage());
        } finally {
            if (ses != null) {
                ses.close();
            }
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObj));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String productId = request.getParameter("productId");

        Gson gson = new Gson();
        JsonObject responseObj = new JsonObject();
        responseObj.addProperty("status", Boolean.FALSE);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            // Load the Product entity by id
            Product product = (Product) session.get(Product.class, Integer.parseInt(productId));

            if (product != null) {
                // Load the Status entity for "Inactive"
                Criteria statusCriteria = session.createCriteria(Status.class);
                statusCriteria.add(Restrictions.eq("name", "Inactive"));
                Status inactiveStatus = (Status) statusCriteria.uniqueResult();

                if (inactiveStatus != null) {
                    // Set the product's status to inactive
                    product.setStatus(inactiveStatus);
                    session.update(product);
                    responseObj.addProperty("status", Boolean.TRUE);
                    responseObj.addProperty("message", "Product status updated to inactive successfully");
                } else {
                    responseObj.addProperty("message", "Inactive status not found in database");
                }
            } else {
                responseObj.addProperty("message", "Product not found with id: " + productId);
            }

            tx.commit();
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            e.printStackTrace();
            responseObj.addProperty("message", "Error occurred: " + e.getMessage());
        } finally {
            session.close();
        }

        response.getWriter().write(gson.toJson(responseObj));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObj = new JsonObject();
        responseObj.addProperty("status", Boolean.FALSE);

        // Parse incoming JSON to Product object
        Product productFromRequest = gson.fromJson(request.getReader(), Product.class);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            // Load the existing product from DB to ensure it exists and to work on a persistent entity
            Product existingProduct = (Product) session.get(Product.class, productFromRequest.getId());
            if (existingProduct == null) {
                responseObj.addProperty("message", "Product not found with id: " + productFromRequest.getId());
            } else {
                // Update fields - you may selectively update fields instead of replacing whole object
                existingProduct.setName(productFromRequest.getName());
                existingProduct.setTitle(productFromRequest.getTitle());
                existingProduct.setDescription(productFromRequest.getDescription());
                existingProduct.setPrice(productFromRequest.getPrice());
                existingProduct.setQty(productFromRequest.getQty());
                existingProduct.setCreated_at(productFromRequest.getCreated_at());

                // For associations like Category and Status, consider loading the referenced entities:
                if (productFromRequest.getCategory() != null && productFromRequest.getCategory().getId() != 0) {
                    Category category = (Category) session.get(Category.class, productFromRequest.getCategory().getId());
                    existingProduct.setCategory(category);
                }
                if (productFromRequest.getStatus() != null && productFromRequest.getStatus().getId() != 0) {
                    Status status = (Status) session.get(Status.class, productFromRequest.getStatus().getId());
                    existingProduct.setStatus(status);
                }

                session.update(existingProduct);

                tx.commit(); // Commit after successful update

                responseObj.addProperty("status", Boolean.TRUE);
                responseObj.addProperty("message", "Product updated successfully");
            }
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            e.printStackTrace();
            responseObj.addProperty("message", "Error occurred: " + e.getMessage());
        } finally {
            session.close();
        }

        // Set response content type
        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObj));
    }
}
