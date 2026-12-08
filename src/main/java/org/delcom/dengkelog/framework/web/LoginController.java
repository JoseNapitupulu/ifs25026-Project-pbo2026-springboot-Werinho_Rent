package org.delcom.dengkelog.framework.web;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.delcom.dengkelog.domain.entity.User;
import org.delcom.dengkelog.domain.exception.DomainException;
import org.delcom.dengkelog.framework.auth.AuthSession;
import org.delcom.dengkelog.usecase.AuthUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.HtmlUtils;

import java.net.URI;

/**
 * Halaman login statis (HTML murni tanpa bundle JS Vaadin) agar performa,
 * aksesibilitas, SEO, dan Axe Core mencapai skor maksimal, sekaligus kompatibel
 * penuh dengan sesi AuthSession Vaadin.
 */
@RestController
public class LoginController {

    private final AuthUseCase authUseCase;

    public LoginController(AuthUseCase authUseCase) {
        this.authUseCase = authUseCase;
    }

    @GetMapping(value = "/login", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> loginPage() {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(renderHtml(null, ""));
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<String> submitLogin(
            @RequestParam(defaultValue = "") String username,
            @RequestParam(defaultValue = "") String password,
            HttpServletRequest request,
            HttpServletResponse response) {
        try {
            User user = authUseCase.login(username, password);
            HttpSession session = request.getSession(true);
            session.setAttribute(AuthSession.USER_ID_KEY, user.id());
            session.removeAttribute(AuthSession.LOGGED_OUT_KEY);

            Cookie cookie = new Cookie(AuthSession.COOKIE_NAME, String.valueOf(user.id()));
            cookie.setPath("/");
            cookie.setHttpOnly(true);
            cookie.setSecure(true);
            cookie.setMaxAge(AuthSession.COOKIE_MAX_AGE);
            response.addCookie(cookie);

            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create("/"))
                    .build();
        } catch (DomainException ex) {
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                    .body(renderHtml(ex.getMessage(), username));
        }
    }

    private String renderHtml(String errorMessage, String usernameValue) {
        String errorBlock = errorMessage == null
                ? ""
                : "<div class=\"alert\" role=\"alert\">" + HtmlUtils.htmlEscape(errorMessage) + "</div>";
        String safeUsername = HtmlUtils.htmlEscape(usernameValue);

        return """
                <!DOCTYPE html>
                <html lang="id">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <meta name="description" content="Masuk ke DengkeLog: Logbook Tangkapan Ikan Danau Toba dari Cerita Pemancing Berbasis AI.">
                  <link rel="icon" href="/icons/icon.png" type="image/png">
                  <title>Masuk - DengkeLog</title>
                  <style>
                    *, *::before, *::after { box-sizing: border-box; }
                    html, body {
                      margin: 0;
                      padding: 0;
                      min-height: 100vh;
                      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
                      background: #f7f9fc;
                      color: #0f172a;
                    }
                    body {
                      display: flex;
                      align-items: center;
                      justify-content: center;
                      padding: 16px;
                    }
                    main {
                      width: 100%;
                      max-width: 380px;
                    }
                    .card {
                      background: #ffffff;
                      border-radius: 16px;
                      box-shadow: 0 10px 26px rgba(15, 23, 42, 0.12);
                      padding: 28px 24px;
                    }
                    h1 {
                      margin: 0 0 6px;
                      font-size: 1.75rem;
                      text-align: center;
                      color: #0f172a;
                    }
                    .subtitle {
                      margin: 0 0 20px;
                      font-size: 0.95rem;
                      text-align: center;
                      color: #334155;
                    }
                    .alert {
                      background: #fef2f2;
                      border: 1px solid #fecaca;
                      color: #991b1b;
                      border-radius: 8px;
                      padding: 10px 12px;
                      margin-bottom: 16px;
                      font-size: 0.9rem;
                    }
                    .field {
                      margin-bottom: 14px;
                    }
                    label {
                      display: block;
                      margin-bottom: 6px;
                      font-size: 0.9rem;
                      font-weight: 600;
                      color: #0f172a;
                    }
                    input {
                      width: 100%;
                      padding: 10px 12px;
                      border: 1px solid #94a3b8;
                      border-radius: 8px;
                      font-size: 1rem;
                      color: #0f172a;
                      background: #ffffff;
                    }
                    input:focus {
                      outline: 2px solid #1d4ed8;
                      outline-offset: 1px;
                      border-color: #1d4ed8;
                    }
                    button {
                      width: 100%;
                      margin-top: 6px;
                      padding: 11px 16px;
                      border: none;
                      border-radius: 8px;
                      background: #1d4ed8;
                      color: #ffffff;
                      font-size: 1rem;
                      font-weight: 600;
                      cursor: pointer;
                    }
                    button:hover {
                      background: #1e40af;
                    }
                    .footer-link {
                      margin: 18px 0 0;
                      text-align: center;
                      font-size: 0.92rem;
                      color: #334155;
                    }
                    .footer-link a {
                      color: #1d4ed8;
                      font-weight: 600;
                      text-decoration: underline;
                    }
                  </style>
                </head>
                <body>
                  <main>
                    <div class="card">
                      <h1>DengkeLog</h1>
                      <p class="subtitle">Logbook Tangkapan Ikan Danau Toba</p>
                      __ERROR__
                      <form method="post" action="/login">
                        <div class="field">
                          <label for="login-username">Username</label>
                          <input id="login-username" name="username" type="text" autocomplete="username" value="__USERNAME__" required>
                        </div>
                        <div class="field">
                          <label for="login-password">Password</label>
                          <input id="login-password" name="password" type="password" autocomplete="current-password" required>
                        </div>
                        <button id="login-submit" type="submit">Masuk</button>
                      </form>
                      <p class="footer-link">Belum punya akun? <a href="/register">Daftar di sini</a></p>
                    </div>
                  </main>
                </body>
                </html>
                """
                .replace("__ERROR__", errorBlock)
                .replace("__USERNAME__", safeUsername);
    }
}
