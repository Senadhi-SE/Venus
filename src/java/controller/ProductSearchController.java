package controller;

import com.google.gson.Gson;
import entity.Product;
import entity.ProductHasColor;
import hibernate.HibernateUtil;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Property;
import org.hibernate.criterion.Restrictions;
import org.hibernate.criterion.Subqueries;

@WebServlet(name = "ProductSearchController", urlPatterns = {"/ProductSearchController"})
public class ProductSearchController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("status", false);

        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
        Session session = null;
        try {
            session = sessionFactory.openSession();

            // Read filters from request parameters
            String nameParam = request.getParameter("name");
            String categoriesParam = request.getParameter("categories"); // comma separated category names
            String minPriceParam = request.getParameter("minPrice");
            String maxPriceParam = request.getParameter("maxPrice");
            String colorsParam = request.getParameter("colors"); // comma separated color hex values

            Criteria criteria = session.createCriteria(Product.class, "product");

            // Join Status and restrict active products
            criteria.createAlias("product.status", "status");
            criteria.add(Restrictions.eq("status.name", "Active"));

            // Filter by name (partial match, case-insensitive)
            if (nameParam != null && !nameParam.trim().isEmpty()) {
                criteria.add(Restrictions.ilike("product.name", "%" + nameParam.trim() + "%"));
            }

            // Filter by categories provided as comma separated names
            if (categoriesParam != null && !categoriesParam.trim().isEmpty()) {
                List<String> categoryList = Arrays.asList(categoriesParam.split(","));
                criteria.createAlias("product.category", "cat");
                criteria.add(Restrictions.in("cat.name", categoryList));
            }

            // Filter by price range
            if (minPriceParam != null && !minPriceParam.trim().isEmpty()) {
                try {
                    double minPrice = Double.parseDouble(minPriceParam);
                    criteria.add(Restrictions.ge("product.price", minPrice));
                } catch (NumberFormatException ignored) {
                }
            }
            if (maxPriceParam != null && !maxPriceParam.trim().isEmpty()) {
                try {
                    double maxPrice = Double.parseDouble(maxPriceParam);
                    criteria.add(Restrictions.le("product.price", maxPrice));
                } catch (NumberFormatException ignored) {
                }
            }

            // Filter by colors using subquery approach (avoiding productHasColors join)
            if (colorsParam != null && !colorsParam.trim().isEmpty()) {
                List<String> colorList = Arrays.asList(colorsParam.split(","));

                DetachedCriteria subquery = DetachedCriteria.forClass(ProductHasColor.class, "phc")
                        .createAlias("phc.color", "color")
                        .setProjection(Property.forName("phc.product.id"))
                        .add(Restrictions.in("color.value", colorList));

                criteria.add(Subqueries.propertyIn("product.id", subquery));
            }

            // To avoid duplicates if multiple colors match
            criteria.setResultTransformer(org.hibernate.Criteria.DISTINCT_ROOT_ENTITY);

            @SuppressWarnings("unchecked")
            List<Product> products = (List<Product>) criteria.list();

            // Return results
            responseMap.put("status", true);
            responseMap.put("products", products);

        } catch (Exception e) {
            e.printStackTrace();
            responseMap.put("message", "Error: " + e.getMessage());
        } finally {
            if (session != null) {
                session.close();
            }
        }

        String json = gson.toJson(responseMap);
        response.getWriter().write(json);
    }
}
