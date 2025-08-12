package service;

import entity.Category;
import hibernate.HibernateUtil;
import java.util.List;
import org.hibernate.Criteria;
import org.hibernate.Session;

public class CategoryService {
    
    private static Session ses;
    
    public static Session getSession() {
        if(ses == null){
            ses = HibernateUtil.getSessionFactory().openSession();
        }
        return ses;
    }
        
    public static List<Category> getAllCategories() {
        Criteria cc = ses.createCriteria(Category.class);
        return cc.list();
    }
    
}
