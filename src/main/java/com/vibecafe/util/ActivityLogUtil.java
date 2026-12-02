package com.vibecafe.util;

import com.vibecafe.dao.ActivityLogDAO;
import com.vibecafe.model.ActivityLog;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class ActivityLogUtil {

    private static final ActivityLogDAO DAO
            = new ActivityLogDAO();

    public static void log(
            HttpServletRequest request,
            String action,
            String module,
            String description) {

        try {

            HttpSession session = request.getSession(false);

            Integer userId = null;
            String username = "Unknown";

            if (session != null) {

                Object user = session.getAttribute("user");

                if (user instanceof Number) {

                    userId = ((Number) user).intValue();

                    username = user.toString();

                } else if (user instanceof com.vibecafe.model.User) {

                    com.vibecafe.model.User u
                            = (com.vibecafe.model.User) user;

                    userId = u.getId();

                    username = u.getFullName();
                }
            }

            ActivityLog log = new ActivityLog();

            log.setUserId(userId);
            log.setUsername(username);
            log.setAction(action);
            log.setModuleName(module);
            log.setDescription(description);
            log.setIpAddress(request.getRemoteAddr());

            DAO.insert(log);

        } catch (Exception e) {

            // Logging không được làm gián đoạn nghiệp vụ chính.
            e.printStackTrace();
        }
    }
}
