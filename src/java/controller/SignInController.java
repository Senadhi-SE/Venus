package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.User;
import hibernate.HibernateUtil;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Criterion;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "SignInController", urlPatterns = {"/SignInController"})
public class SignInController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        System.out.println("requested recieved");
        Gson gson = new Gson();
        HttpSession s = request.getSession();

        // creating response Object
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);
        // creating response Object - end

        try {
            JsonObject fromJson = gson.fromJson(request.getReader(), JsonObject.class);

            // unloading request data        
            String email = fromJson.get("email").getAsString();
            String pwd = fromJson.get("pwd").getAsString();
            // unloading request data - end

            //validating the data
            if (email.isEmpty()) {
                responseObject.addProperty("message", "email cannot be null");
            } else if (!Util.isEmailValid(email)) {
                responseObject.addProperty("message", "Invalid email format");
            } else if (pwd.isEmpty()) {
                responseObject.addProperty("message", "password cannot be null");
            } else if (!Util.isPasswordValid(pwd)) {
                responseObject.addProperty("message", "Invalid password format");
            } else {
                //searching user
                Session ses = HibernateUtil.getSessionFactory().openSession();

                Criteria cc = ses.createCriteria(User.class);
                Criterion c1 = Restrictions.eq("email", email);
                Criterion c2 = Restrictions.eq("password", pwd);
                cc.add(c1);
                cc.add(c2);

                User user = (User) cc.uniqueResult();
                if (user == null) {
                    responseObject.addProperty("message", "Invalid Username or password");
                } else {
                    s.setAttribute("user", user);
                    responseObject.addProperty("status", Boolean.TRUE);
                    responseObject.addProperty("message", "Login Succssfull");
                }
                //searching user - end
            }
            //validating the data - end        

        } catch (Exception e) {
            e.printStackTrace();
            responseObject.addProperty("message", "Server Side error occured,Try again shortly");
        }

        //preparing response to send
        response.getWriter().write(gson.toJson(responseObject));                     
    }

}
