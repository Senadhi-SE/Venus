package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import entity.Color;
import hibernate.HibernateUtil;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;

@WebServlet(name = "ColorController", urlPatterns = {"/ColorController"})
public class ColorController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        //creating the responseObj
        JsonObject responseObj = new JsonObject();
        
        //fetching colors
        Session ses = HibernateUtil.getSessionFactory().openSession();
        
        Criteria cc = ses.createCriteria(Color.class);        
        List<Color> colorList = cc.list();
        
        responseObj.add("colorList", gson.toJsonTree(colorList));
        //fetching colors
        
        //printing the responseObject 
        System.out.println(responseObj);
        
        //sending the response as a json
        responseObj.addProperty("status", Boolean.TRUE);        
        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObj));
    }
    
}
