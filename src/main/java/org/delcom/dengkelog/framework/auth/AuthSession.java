package org.delcom.dengkelog.framework.auth;

import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.WrappedSession;
import org.delcom.dengkelog.domain.entity.User;
import org.delcom.dengkelog.domain.repository.IUserRepository;

/**
 * Menyimpan sesi login murni di sisi server (HttpSession / WrappedSession).
 * Tidak menyimpan atau mempercayai UID/UUID di cookie klien untuk mencegah
 * pemalsuan sesi (account takeover).
 */
public final class AuthSession {

    public static final String USER_ID_KEY = "dengkelog.userId";
    public static final String LOGGED_OUT_KEY = "dengkelog.loggedOut";

    private AuthSession() {
    }

    public static void login(User user) {
        WrappedSession session = session();
        session.setAttribute(USER_ID_KEY, user.id());
        session.removeAttribute(LOGGED_OUT_KEY);
    }

    public static void logout() {
        WrappedSession session = session();
        session.removeAttribute(USER_ID_KEY);
        session.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        session.invalidate();
    }

    public static User currentUser(IUserRepository userRepository) {
        VaadinSession vaadinSession = VaadinSession.getCurrent();
        if (vaadinSession == null) {
            return null;
        }
        WrappedSession session = vaadinSession.getSession();
        if (session == null || Boolean.TRUE.equals(session.getAttribute(LOGGED_OUT_KEY))) {
            return null;
        }
        Integer userId = (Integer) session.getAttribute(USER_ID_KEY);
        if (userId == null) {
            return null;
        }
        return userRepository.findById(userId).orElse(null);
    }

    private static WrappedSession session() {
        VaadinSession vaadinSession = VaadinSession.getCurrent();
        if (vaadinSession == null) {
            throw new IllegalStateException("Tidak ada sesi Vaadin aktif.");
        }
        return vaadinSession.getSession();
    }
}
