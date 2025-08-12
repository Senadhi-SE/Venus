package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.User;
import hibernate.HibernateUtil;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import org.hibernate.Session;

@WebServlet(name = "VerificationController", urlPatterns = {"/VerificationController"})
public class UserVerificationController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //initialising response
        JsonObject responseObject = new JsonObject();
        response.setContentType("application/json");
        responseObject.addProperty("status", Boolean.FALSE);

        Gson gson = new Gson();

        try {
            //unloading data
            JsonObject fromJson = gson.fromJson(request.getReader(), JsonObject.class);
            String code = fromJson.get("verification-code").getAsString();
            //unloading data - end

            //validating the data
            if (code.isEmpty()) {
                responseObject.addProperty("message", "Verification code cannot be null");
            } else if (Util.isCodeValid(code)) {
                responseObject.addProperty("message", "Invalid code format");
            } else {
                //processing
                Session ses = HibernateUtil.getSessionFactory().openSession();
                User u = (User) request.getSession().getAttribute("user");  //check whether the false parameter is needed (my)
                User user = (User) ses.load(User.class, u.getId());
                if (user.getVerified_status().equals(code)) {

                    user.setVerified_status("verified");
                    ses.update(user);
                    ses.beginTransaction().commit();

                    //updating the session data
                    request.getSession().setAttribute("user", user);

                    responseObject.addProperty("status", Boolean.TRUE);
                    responseObject.addProperty("message", "User Verified");
                } else {
                    responseObject.addProperty("message", "Invalid verification code");
                }
                //processing - end
            }
            //validating the data -end
        } catch (Exception e) {
            e.printStackTrace();
            responseObject.addProperty("message", "Server Side error occured,Try again shortly");
        }

        //preparing response to send
        response.getWriter().write(gson.toJson(responseObject));        
    }

}
