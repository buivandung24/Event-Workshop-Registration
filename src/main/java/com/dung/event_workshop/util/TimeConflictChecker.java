package com.dung.event_workshop.util;

import com.dung.event_workshop.entity.Session;

import java.util.List;

public class TimeConflictChecker {

    /**
     * Kiểm tra xem có session nào trùng thời gian không
     * @return true nếu có conflict
     */
    public static boolean hasConflict(List<Session> sessions) {
        if (sessions == null || sessions.size() <= 1) {
            return false;
        }

        for (int i = 0; i < sessions.size(); i++) {
            for (int j = i + 1; j < sessions.size(); j++) {
                Session s1 = sessions.get(i);
                Session s2 = sessions.get(j);

                // Nếu có overlap thời gian
                if (s1.getEndTime().isAfter(s2.getStartTime()) &&
                    s2.getEndTime().isAfter(s1.getStartTime())) {
                    return true;
                }
            }
        }
        return false;
    }
}
