package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.Invoice;
import entity.User;
import hibernate.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "InvoiceController", urlPatterns = {"/InvoiceController"})
public class InvoiceController extends HttpServlet {

    private Gson gson = new Gson();

    // Create new invoice (POST)
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        JsonObject responseObj = new JsonObject();
        Transaction tx = null;

        try {
            // Parse JSON to Invoice
            Invoice invoice = gson.fromJson(request.getReader(), Invoice.class);

            // Validation: total positive integer
            if (invoice.getTotal() == null || invoice.getTotal() <= 0) {
                respondWithMessage(response, responseObj, false, "Total must be a positive integer.");
                return;
            }

            // Validation: items not empty and valid JSON string
            if (invoice.getItems() == null || invoice.getItems().isEmpty()) {
                respondWithMessage(response, responseObj, false, "Items cannot be empty.");
                return;
            }
            try {
                gson.fromJson(invoice.getItems(), Object.class);
            } catch (Exception e) {
                respondWithMessage(response, responseObj, false, "Items field must be a valid JSON string.");
                return;
            }

            // Set createdAt automatically
            invoice.setCreatedAt(new Date());

            tx = session.beginTransaction();
            session.save(invoice);
            tx.commit();

            responseObj.addProperty("status", true);
            responseObj.add("invoice", gson.toJsonTree(invoice));
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            respondWithMessage(response, responseObj, false, "Error: " + e.getMessage());
        } finally {
            session.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObj));
    }

    // Get invoice by ID or get all invoices (GET)
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        JsonObject responseObj = new JsonObject();

        try {
            String idParam = request.getParameter("id");
            if (idParam != null) {
                // Validate id parameter
                Integer id = parsePositiveInteger(idParam);
                if (id == null) {
                    respondWithMessage(response, responseObj, false, "ID parameter must be a positive integer.");
                    return;
                }

                Invoice invoice = (Invoice) session.get(Invoice.class, id);
                if (invoice != null) {
                    responseObj.addProperty("status", true);
                    responseObj.add("invoice", gson.toJsonTree(invoice));
                } else {
                    respondWithMessage(response, responseObj, false, "Invoice not found");
                }
            } else {
                // Get all invoices
//                List<Invoice> invoices = session.createCriteria(Invoice.class).list();
                Criteria cc = session.createCriteria(Invoice.class);
                User u = (User) request.getSession().getAttribute("user");
                cc.add(Restrictions.eq("user.id", u.getId()));
                List<Invoice> invoices = cc.list();
                responseObj.addProperty("status", true);
                responseObj.add("invoices", gson.toJsonTree(invoices));
            }
        } catch (Exception e) {
            respondWithMessage(response, responseObj, false, "Error: " + e.getMessage());
        } finally {
            session.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObj));
    }

    // Update invoice (PUT)
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        JsonObject responseObj = new JsonObject();

        try {
            Invoice incomingInvoice = gson.fromJson(request.getReader(), Invoice.class);

            // Validate id
            if (incomingInvoice.getId() == null || incomingInvoice.getId() <= 0) {
                respondWithMessage(response, responseObj, false, "Valid invoice ID is required.");
                return;
            }

            // Validate total
            if (incomingInvoice.getTotal() == null || incomingInvoice.getTotal() <= 0) {
                respondWithMessage(response, responseObj, false, "Total must be a positive integer.");
                return;
            }

            // Validate items
            if (incomingInvoice.getItems() == null || incomingInvoice.getItems().isEmpty()) {
                respondWithMessage(response, responseObj, false, "Items cannot be empty.");
                return;
            }
            try {
                gson.fromJson(incomingInvoice.getItems(), Object.class);
            } catch (Exception e) {
                respondWithMessage(response, responseObj, false, "Items field must be a valid JSON string.");
                return;
            }

            tx = session.beginTransaction();

            Invoice existingInvoice = (Invoice) session.get(Invoice.class, incomingInvoice.getId());
            if (existingInvoice == null) {
                respondWithMessage(response, responseObj, false, "Invoice not found");
            } else {
                existingInvoice.setTotal(incomingInvoice.getTotal());
                existingInvoice.setItems(incomingInvoice.getItems());
                // Do NOT update createdAt
                session.update(existingInvoice);
                tx.commit();

                responseObj.addProperty("status", true);
                responseObj.add("invoice", gson.toJsonTree(existingInvoice));
            }
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            respondWithMessage(response, responseObj, false, "Error: " + e.getMessage());
        } finally {
            session.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObj));
    }

    // Delete invoice by ID (DELETE)
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        JsonObject responseObj = new JsonObject();

        try {
            String idParam = request.getParameter("id");

            if (idParam == null) {
                respondWithMessage(response, responseObj, false, "ID parameter is required");
                return;
            }

            Integer id = parsePositiveInteger(idParam);
            if (id == null) {
                respondWithMessage(response, responseObj, false, "ID parameter must be a positive integer");
                return;
            }

            tx = session.beginTransaction();

            Invoice invoice = (Invoice) session.get(Invoice.class, id);
            if (invoice == null) {
                respondWithMessage(response, responseObj, false, "Invoice not found");
            } else {
                session.delete(invoice);
                tx.commit();
                respondWithMessage(response, responseObj, true, "Invoice deleted");
            }
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            respondWithMessage(response, responseObj, false, "Error: " + e.getMessage());
        } finally {
            session.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObj));
    }

    // Utility methods
    private void respondWithMessage(HttpServletResponse response, JsonObject responseObj, boolean status, String message) throws IOException {
        responseObj.addProperty("status", status);
        responseObj.addProperty("message", message);
        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObj));
    }

    private Integer parsePositiveInteger(String str) {
        try {
            int val = Integer.parseInt(str);
            if (val <= 0) {
                return null;
            }
            return val;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
