package controller;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.Cart;
import entity.Product;
import entity.User;
import hibernate.HibernateUtil;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "CartController", urlPatterns = {"/CartController"})
public class CartController extends HttpServlet {

    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        System.out.println("get req recieved for cart controller");
        JsonObject responseObj = new JsonObject();
        responseObj.addProperty("status", Boolean.FALSE);
        response.setContentType("application/json");
        User u = (User) request.getSession().getAttribute("user");
        String userIdStr = String.valueOf(u.getId());

        if (userIdStr == null) {
            responseObj.addProperty("message", "user id cannot be null");
            response.getWriter().write(gson.toJson(responseObj));
            return;
        }

        int userId;
        try {
            userId = Integer.parseInt(userIdStr);
        } catch (NumberFormatException e) {
            responseObj.addProperty("message", "Invalid user id");
            response.getWriter().write(gson.toJson(responseObj));
            return;
        }

        Session ses = null;
        try {
            ses = HibernateUtil.getSessionFactory().openSession();

            Criteria cc = ses.createCriteria(Cart.class);
            cc.add(Restrictions.eq("user.id", userId));
            @SuppressWarnings("unchecked")
            List<Cart> cartItems = cc.list();

            responseObj.addProperty("status", Boolean.TRUE);
            responseObj.addProperty("message", "Cart retrieval success");
            for (Cart cartItem : cartItems) {
                cartItem.setUser(null);
            }
            responseObj.add("cartData", gson.toJsonTree(cartItems));
        } catch (Exception e) {
            responseObj.addProperty("message", "Error occurred: " + e.getMessage());
        } finally {
            if (ses != null) {
                ses.close();
            }
        }

        response.getWriter().write(gson.toJson(responseObj));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        /*
     * Add a cart item OR if item exists, update quantity accordingly.
     * Expected JSON payload:
     * {
     *    "userId": 1,
     *    "productId": 10,
     *    "qty": 3
     * }
         */
        JsonObject responseObj = new JsonObject();
        responseObj.addProperty("status", Boolean.FALSE);
        response.setContentType("application/json");

        Session ses = null;
        Transaction tx = null;

        try {
            JsonObject jsonInput = JsonParser.parseReader(request.getReader()).getAsJsonObject();

            User u = (User) request.getSession().getAttribute("user");
            int userId = u.getId();
            int productId = jsonInput.get("productId").getAsInt();
            int qty = jsonInput.get("qty").getAsInt();

            if (qty <= 0) {
                responseObj.addProperty("message", "Quantity must be greater than zero");
                response.getWriter().write(gson.toJson(responseObj));
                return;
            }

            ses = HibernateUtil.getSessionFactory().openSession();
            tx = ses.beginTransaction();

            // Check if cart item exists for this user and product
            Criteria cc = ses.createCriteria(Cart.class);
            cc.add(Restrictions.eq("user.id", userId));
            cc.add(Restrictions.eq("product.id", productId));
            Cart existingCartItem = (Cart) cc.uniqueResult();

            if (existingCartItem != null) {
                // Update quantity
                existingCartItem.setQty(existingCartItem.getQty() + qty);
                ses.update(existingCartItem);
            } else {
                // Create new cart item
                Cart newCartItem = new Cart();
                newCartItem.setQty(qty);

                // Load User and Product proxies (optional: load from session or DB)
                User user = (User) ses.load(User.class, userId);
                Product product = (Product) ses.load(Product.class, productId);

                newCartItem.setUser(user);
                newCartItem.setProduct(product);

                ses.save(newCartItem);
            }

            tx.commit();

            responseObj.addProperty("status", Boolean.TRUE);
            responseObj.addProperty("message", "Product added/updated in cart successfully");

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            e.printStackTrace(); // Log full stack trace for debugging

            // Provide fallback error message if e.getMessage() is null or empty
            String errorMsg = (e.getMessage() != null && !e.getMessage().trim().isEmpty()) ? e.getMessage() : "Unknown error occurred";
            responseObj.addProperty("message", "Error occurred: " + errorMsg);

            // Set HTTP 500 Internal Server Error status for clear signaling
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        } finally {
            if (ses != null) {
                ses.close();
            }
        }

        response.getWriter().write(gson.toJson(responseObj));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        /*
         * Update the quantity of an existing cart item.
         * Expected JSON payload:
         * {
         *    "cartId": 123,
         *    "qty": 5
         * }
         */
        JsonObject responseObj = new JsonObject();
        responseObj.addProperty("status", Boolean.FALSE);
        response.setContentType("application/json");

        Session ses = null;
        Transaction tx = null;

        try {
            JsonObject jsonInput = JsonParser.parseReader(request.getReader()).getAsJsonObject();

            int cartId = jsonInput.get("cartId").getAsInt();
            int qty = jsonInput.get("qty").getAsInt();

            if (qty <= 0) {
                responseObj.addProperty("message", "Quantity must be greater than zero");
                response.getWriter().write(gson.toJson(responseObj));
                return;
            }

            ses = HibernateUtil.getSessionFactory().openSession();
            Cart cartItem = (Cart) ses.get(Cart.class, cartId);

            if (cartItem == null) {
                responseObj.addProperty("message", "Cart item not found");
                response.getWriter().write(gson.toJson(responseObj));
                return;
            }

            tx = ses.beginTransaction();
            cartItem.setQty(qty);
            ses.update(cartItem);
            tx.commit();

            responseObj.addProperty("status", Boolean.TRUE);
            responseObj.addProperty("message", "Cart item updated successfully");

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            responseObj.addProperty("message", "Error occurred: " + e.getMessage());
        } finally {
            if (ses != null) {
                ses.close();
            }
        }

        response.getWriter().write(gson.toJson(responseObj));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        /*
     * Delete a cart item by cart ID OR
     * Delete all cart items by user ID if userID param is passed.
     * 
     * Expected:
     * - /CartController?cartId=123 (delete one item)
     * - /CartController?userId=456 (delete all cart items of that user)
         */
        JsonObject responseObj = new JsonObject();
        responseObj.addProperty("status", Boolean.FALSE);
        response.setContentType("application/json");

        String cartIdStr = request.getParameter("cartId");
        User u = (User) request.getSession().getAttribute("user");
        String userIdStr = String.valueOf(u.getId());

        Session ses = null;
        Transaction tx = null;

        try {
            ses = HibernateUtil.getSessionFactory().openSession();

            if (userIdStr != null) {
                // Bulk delete all cart items for userId
                int userId;
                try {
                    userId = Integer.parseInt(userIdStr);
                } catch (NumberFormatException e) {
                    responseObj.addProperty("message", "Invalid userId");
                    response.getWriter().write(new Gson().toJson(responseObj));
                    return;
                }

                tx = ses.beginTransaction();

                // Fetch all cart items for the user
                Criteria cc = ses.createCriteria(Cart.class);
                cc.add(Restrictions.eq("user.id", userId));
                @SuppressWarnings("unchecked")
                List<Cart> cartItems = cc.list();

                if (cartItems.isEmpty()) {
                    tx.commit();
                    responseObj.addProperty("status", Boolean.TRUE);
                    responseObj.addProperty("message", "No cart items found for user to delete");
                    response.getWriter().write(new Gson().toJson(responseObj));
                    return;
                }

                // Delete all fetched items
                for (Cart cartItem : cartItems) {
                    ses.delete(cartItem);
                }

                tx.commit();

                responseObj.addProperty("status", Boolean.TRUE);
                responseObj.addProperty("message", "All cart items deleted for user " + userId);

            } else if (cartIdStr != null) {
                // Delete individual cart item by cartId
                int cartId;
                try {
                    cartId = Integer.parseInt(cartIdStr);
                } catch (NumberFormatException e) {
                    responseObj.addProperty("message", "Invalid cartId");
                    response.getWriter().write(new Gson().toJson(responseObj));
                    return;
                }

                Cart cartItem = (Cart) ses.get(Cart.class, cartId);

                if (cartItem == null) {
                    responseObj.addProperty("message", "Cart item not found");
                    response.getWriter().write(new Gson().toJson(responseObj));
                    return;
                }

                tx = ses.beginTransaction();
                ses.delete(cartItem);
                tx.commit();

                responseObj.addProperty("status", Boolean.TRUE);
                responseObj.addProperty("message", "Cart item deleted successfully");

            } else {
                // Missing required params
                responseObj.addProperty("message", "Either cartId or userId parameter is required");
                response.getWriter().write(new Gson().toJson(responseObj));
                return;
            }
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            responseObj.addProperty("message", "Error occurred: " + e.getMessage());
        } finally {
            if (ses != null) {
                ses.close();
            }
        }

        response.getWriter().write(new Gson().toJson(responseObj));
    }
}
