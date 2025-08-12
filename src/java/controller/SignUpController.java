package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.User;
import hibernate.HibernateUtil;
import java.io.IOException;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.EmailTemplateUtil;
import model.Mail;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Criterion;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "SignUpController", urlPatterns = {"/SignUpController"})
public class SignUpController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        System.out.println("request Recieved");

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        Session ses = HibernateUtil.getSessionFactory().openSession();
        responseObject.addProperty("status", Boolean.FALSE);
        response.setContentType("application/json");

        try {
            JsonObject fromJson = gson.fromJson(request.getReader(), JsonObject.class);

            String fname = fromJson.get("fname").getAsString();
            String lname = fromJson.get("lname").getAsString();
            final String email = fromJson.get("email").getAsString();
            String pwd = fromJson.get("pwd").getAsString();

            Criteria cc = ses.createCriteria(User.class);
            Criterion c = Restrictions.eq("email", email);
            cc.add(c);

            //verification 
            if (fname.isEmpty()) {
                responseObject.addProperty("message", "first name cannot be null");
            } else if (lname.isEmpty()) {
                responseObject.addProperty("message", "last name cannot be null");
            } else if (email.isEmpty()) {
                responseObject.addProperty("message", "email cannot be null");
            } else if (!Util.isEmailValid(email)) {
                responseObject.addProperty("message", "invalid email address");
            } else if (pwd.isEmpty()) {
                responseObject.addProperty("message", "password cannot be null");
            } else if (!Util.isPasswordValid(pwd)) {
                responseObject.addProperty("message", "invalid password");
            } else if (cc.uniqueResult() != null) {
                responseObject.addProperty("message", "User with same email already exists");
            } else {

                User user = new User();

                //generating verification code
                final String verificationCode = Util.generateCode();
                //generating verification code - end            

                // inserting user data
                user.setFname(fname);
                user.setLname(lname);
                user.setEmail(email);
                user.setPassword(pwd);
                user.setVerified_status(verificationCode);
                user.setCreated_at(new Date());

                ses.save(user);
                ses.beginTransaction().commit();
                // inserting user data - end

                //sending email
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        //Mail.sendMail(email, "SmartTrade - Verification", "<h1>" + verificationCode + "</h1>");
                        String htmlContent = EmailTemplateUtil.generateVerificationEmail(verificationCode);
                        Mail.sendMail(email, "Email Verification", htmlContent);
                    }
                }).start();
                //sending email - end

                request.getSession().setAttribute("user", user);

                // response message 
                responseObject.addProperty("status", Boolean.TRUE);
                responseObject.addProperty("message", "User-Reg-200");
                // response message - end                

            }
            //verification - end  

        } catch (Exception e) {
            e.printStackTrace();
            responseObject.addProperty("message", "Server Side error occured,Try again shortly");
        }

        //preparing response to send
        response.getWriter().write(gson.toJson(responseObject));
    }   
}
