package com.personal.devDictionary.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class Common {
    public static Long getLoginUserId(HttpServletRequest request){
        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }
        return (Long) session.getAttribute("LOGIN_USER_ID");
    }
}
