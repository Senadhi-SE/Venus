/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.Template;
import java.io.StringWriter;
import java.util.Properties;

public class EmailTemplateUtil {

    public static String generateVerificationEmail(String verificationCode) {
        Properties props = new Properties();
        // Load templates from the classpath        
        props.setProperty("resource.loaders", "class");
        props.setProperty("resource.loader.class.class", "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");

        VelocityEngine ve = new VelocityEngine(props);
        ve.init();

        Template template = ve.getTemplate("resources//templates//verification_email.vm", "UTF-8");

        VelocityContext context = new VelocityContext();
        context.put("code", verificationCode);

        StringWriter writer = new StringWriter();
        template.merge(context, writer);
        return writer.toString();
    }
}
