package com.smartcontactmanager.helper;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Component
public class SessionHelper {

    public void removeMessageFromSession() {
        try {
            // Get current request attributes
            ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attr != null) {
                HttpServletRequest request = attr.getRequest();
                HttpSession session = request.getSession(false); // false = don't create if it doesn't exist

                if (session != null) {
                    session.removeAttribute("message");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
