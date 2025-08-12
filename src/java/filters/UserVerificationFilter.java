package filters;

import entity.User;
import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebFilter(filterName = "UserVerificationFilter", urlPatterns = {"/verify-account.html"})
public class UserVerificationFilter implements Filter{

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession ses = req.getSession(false);
        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setHeader("Expires", "0");
        
        //check whether a logged user
        if (ses != null && ses.getAttribute("user") != null) {            
            User u = (User)ses.getAttribute("user");
            
            //check whether the user is verified or not
            if(u.getVerified_status().equals("verified")){
                res.sendRedirect("index.html");
            }else{
                chain.doFilter(request, response);
            }
        } else {
            res.sendRedirect("sign-in.html");
        }
    }

    @Override
    public void destroy() {
        
    }
    
}
