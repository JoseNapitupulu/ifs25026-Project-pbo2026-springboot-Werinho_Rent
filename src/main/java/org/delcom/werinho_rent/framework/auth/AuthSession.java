package org.delcom.werinho_rent.framework.auth;

import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.WrappedSession;
import jakarta.servlet.http.Cookie;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.repository.IUserRepository;

/**
 * Menyimpan sesi login pada VaadinSession + HTTP session + cookie.
 * Flag LOGGED_OUT_KEY mencegah sesi dipulihkan kembali setelah logout.
 */
public final class AuthSession {

    private static final String USER_ID_KEY = "dengkelog.userId";
    private static final String LOGGED_OUT_KEY = "dengkelog.loggedOut";
    private static final String COOKIE_NAME = "dengkelog_uid";
    private static final int COOKIE_MAX_AGE = 8 * 60 * 60;

    private AuthSession() {
    }

    public static void login(User user) {
        WrappedSession session = session();
        session.setAttribute(USER_ID_KEY, user.id());
        session.removeAttribute(LOGGED_OUT_KEY);
        writeCookie(user.id());
    }

    public static void logout() {
        WrappedSession session = session();
        session.removeAttribute(USER_ID_KEY);
        session.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        writeCookie(null);
    }

    public static User currentUser(IUserRepository userRepository) {
        VaadinSession vaadinSession = VaadinSession.getCurrent();
        if (vaadinSession == null) {
            return null;
        }
        WrappedSession session = vaadinSession.getSession();
        if (Boolean.TRUE.equals(session.getAttribute(LOGGED_OUT_KEY))) {
            return null;
        }
        Integer userId = (Integer) session.getAttribute(USER_ID_KEY);
        if (userId == null) {
            userId = readCookie();
        }
        if (userId == null) {
            return null;
        }
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return null;
        }
        session.setAttribute(USER_ID_KEY, user.id());
        return user;
    }

    private static WrappedSession session() {
        VaadinSession vaadinSession = VaadinSession.getCurrent();
        if (vaadinSession == null) {
            throw new IllegalStateException("Tidak ada sesi Vaadin aktif.");
        }
        return vaadinSession.getSession();
    }

    private static void writeCookie(Integer userId) {
        VaadinService service = VaadinService.getCurrent();
        if (service == null || service.getCurrentResponse() == null) {
            return;
        }
        Cookie cookie = new Cookie(COOKIE_NAME, userId == null ? "" : String.valueOf(userId));
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setMaxAge(userId == null ? 0 : COOKIE_MAX_AGE);
        service.getCurrentResponse().addCookie(cookie);
    }

    private static Integer readCookie() {
        VaadinService service = VaadinService.getCurrent();
        if (service == null || service.getCurrentRequest() == null) {
            return null;
        }
        Cookie[] cookies = service.getCurrentRequest().getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (COOKIE_NAME.equals(cookie.getName())) {
                try {
                    return Integer.valueOf(cookie.getValue());
                } catch (NumberFormatException e) {
                    return null;
                }
            }
        }
        return null;
    }
}
