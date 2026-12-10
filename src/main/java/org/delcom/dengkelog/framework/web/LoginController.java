package org.delcom.dengkelog.framework.web;

import jakarta.servlet.http.HttpServletRequest;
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
 * Halaman login statis (HTML murni tanpa bundle JS Vaadin) dengan desain
 * Lake Toba editorial, performa & aksesibilitas maksimal, serta kompatibel
 * penuh dengan sesi HttpSession AuthSession Vaadin.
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
            HttpServletRequest request) {
        try {
            User user = authUseCase.login(username, password);
            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute(AuthSession.USER_ID_KEY, user.id());
            session.removeAttribute(AuthSession.LOGGED_OUT_KEY);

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
                      background-color: #E4EAEF;
                      color: #0F172A;
                    }
                    body {
                      position: relative;
                      display: flex;
                      flex-direction: column;
                      background-color: #E4EAEF;
                      overflow-x: hidden;
                    }
                    .hero-backdrop {
                      position: absolute;
                      top: 0;
                      left: 0;
                      right: 0;
                      height: 520px;
                      background: url('/icons/toba-hero.jpg') center / cover no-repeat;
                      pointer-events: none;
                      z-index: 0;
                    }
                    .hero-backdrop::after {
                      content: "";
                      position: absolute;
                      inset: 0;
                      background: linear-gradient(
                        to bottom,
                        rgba(6, 27, 37, 0.78) 0%,
                        rgba(14, 47, 62, 0.42) 45%,
                        rgba(228, 234, 239, 0.85) 82%,
                        #E4EAEF 100%
                      );
                    }
                    header {
                      position: relative;
                      z-index: 1;
                      width: 100%;
                      max-width: 1120px;
                      margin: 0 auto;
                      padding: 20px 24px 8px;
                      display: flex;
                      align-items: center;
                      justify-content: space-between;
                    }
                    .brand {
                      display: inline-flex;
                      align-items: center;
                      gap: 12px;
                      text-decoration: none;
                    }
                    .brand-box {
                      width: 40px;
                      height: 40px;
                      border-radius: 12px;
                      background: #FFFFFF;
                      padding: 4px;
                      display: flex;
                      align-items: center;
                      justify-content: center;
                      box-shadow: 0 2px 8px rgba(6, 27, 37, 0.25);
                    }
                    .brand-box img {
                      width: 32px;
                      height: 32px;
                      object-fit: contain;
                    }
                    .brand-name {
                      font-size: 1.15rem;
                      font-weight: 700;
                      letter-spacing: -0.02em;
                      color: #FFFFFF;
                    }
                    .brand-name span {
                      color: #38BDF8;
                    }
                    main {
                      position: relative;
                      z-index: 1;
                      flex: 1;
                      display: flex;
                      flex-direction: column;
                      align-items: center;
                      justify-content: center;
                      padding: 8px 16px 48px;
                    }
                    .hero-copy {
                      text-align: center;
                      max-width: 520px;
                      margin: 0 auto 24px;
                    }
                    h1 {
                      margin: 0 0 8px;
                      font-size: 1.85rem;
                      font-weight: 700;
                      letter-spacing: -0.02em;
                      color: #FFFFFF;
                      text-shadow: 0 1px 4px rgba(6, 27, 37, 0.45);
                    }
                    .hero-sub {
                      margin: 0;
                      font-size: 0.92rem;
                      line-height: 1.55;
                      color: #F1F5F9;
                      text-shadow: 0 1px 3px rgba(6, 27, 37, 0.4);
                    }
                    .card {
                      width: 100%;
                      max-width: 440px;
                      background: #FAFBFD;
                      border: 1px solid rgba(203, 213, 225, 0.8);
                      border-radius: 16px;
                      box-shadow: 0 14px 32px rgba(15, 23, 42, 0.14);
                      padding: 28px 26px;
                    }
                    .mode-switch {
                      display: grid;
                      grid-template-columns: 1fr 1fr;
                      gap: 4px;
                      padding: 4px;
                      margin-bottom: 22px;
                      border-radius: 12px;
                      background: rgba(226, 232, 240, 0.85);
                      border: 1px solid rgba(203, 213, 225, 0.7);
                    }
                    .mode-item {
                      display: block;
                      text-align: center;
                      padding: 8px 12px;
                      border-radius: 8px;
                      font-size: 0.8rem;
                      font-weight: 600;
                      text-decoration: none;
                      color: #334155;
                    }
                    .mode-item.active {
                      background: #FAFBFD;
                      color: #0B4F6C;
                      box-shadow: 0 1px 3px rgba(15, 23, 42, 0.08);
                    }
                    h2 {
                      margin: 0 0 4px;
                      font-size: 1.25rem;
                      font-weight: 600;
                      color: #0F172A;
                    }
                    .card-sub {
                      margin: 0 0 20px;
                      font-size: 0.84rem;
                      color: #475569;
                    }
                    .alert {
                      background: #FEF2F2;
                      border: 1px solid #FECACA;
                      color: #991B1B;
                      border-radius: 8px;
                      padding: 10px 12px;
                      margin-bottom: 16px;
                      font-size: 0.875rem;
                    }
                    .field {
                      margin-bottom: 14px;
                    }
                    label {
                      display: block;
                      margin-bottom: 6px;
                      font-size: 0.875rem;
                      font-weight: 600;
                      color: #1E293B;
                    }
                    input {
                      width: 100%;
                      height: 44px;
                      padding: 0 12px;
                      border: 1px solid #CBD5E1;
                      border-radius: 8px;
                      font-size: 0.95rem;
                      color: #0F172A;
                      background: #FFFFFF;
                    }
                    input:focus {
                      outline: 2px solid #0B4F6C;
                      outline-offset: 1px;
                      border-color: #0B4F6C;
                    }
                    button {
                      width: 100%;
                      height: 44px;
                      margin-top: 6px;
                      padding: 0 16px;
                      border: none;
                      border-radius: 8px;
                      background: #0B4F6C;
                      color: #FFFFFF;
                      font-size: 0.95rem;
                      font-weight: 600;
                      cursor: pointer;
                    }
                    button:hover {
                      background: #093E55;
                    }
                    .context-strip {
                      margin: 24px 0 0;
                      text-align: center;
                      font-size: 0.8rem;
                      color: #334155;
                    }
                  </style>
                </head>
                <body>
                  <div class="hero-backdrop" aria-hidden="true"></div>
                  <header>
                    <a class="brand" href="/login">
                      <span class="brand-box">
                        <img src="/icons/dengkelog-mark.png" alt="Logo DengkeLog" width="32" height="32">
                      </span>
                      <span class="brand-name">Dengke<span>Log</span></span>
                    </a>
                  </header>
                  <main>
                    <div class="hero-copy">
                      <h1>Logbook Tangkapan Ikan Danau Toba</h1>
                      <p class="hero-sub">Catat hasil pancing, jaring, dan bubu secara rapi atau ekstrak otomatis dari cerita memancing harian dengan AI.</p>
                    </div>
                    <div class="card">
                      <nav class="mode-switch" aria-label="Pilih mode autentikasi">
                        <a class="mode-item active" href="/login" aria-current="page">Masuk</a>
                        <a class="mode-item" href="/register">Daftar Akun</a>
                      </nav>
                      <h2>Masuk ke akun Anda</h2>
                      <p class="card-sub">Gunakan akun pemancing atau administrator terdaftar.</p>
                      __ERROR__
                      <form method="post" action="/login">
                        <div class="field">
                          <label for="login-username">Username</label>
                          <input id="login-username" name="username" type="text" autocomplete="username" placeholder="Masukkan username" value="__USERNAME__" required>
                        </div>
                        <div class="field">
                          <label for="login-password">Password</label>
                          <input id="login-password" name="password" type="password" autocomplete="current-password" placeholder="Masukkan password" required>
                        </div>
                        <button id="login-submit" type="submit">Masuk ke Logbook</button>
                      </form>
                    </div>
                    <p class="context-strip">Balige &middot; Samosir &middot; Parapat &middot; Silalahi &middot; Pancing, Jaring &amp; Bubu &middot; Ekstraksi Cerita AI</p>
                  </main>
                </body>
                </html>
                """
                .replace("__ERROR__", errorBlock)
                .replace("__USERNAME__", safeUsername);
    }
}
