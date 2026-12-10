package org.delcom.dengkelog.framework.view;

import org.delcom.dengkelog.domain.exception.DomainException;
import org.delcom.dengkelog.usecase.AuthUseCase;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("register")
@PageTitle("Daftar - DengkeLog")
public class RegisterView extends VerticalLayout {

    private final AuthUseCase authUseCase;

    private final TextField fullName = new TextField("Nama Lengkap");
    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final Button submitButton = new Button("Daftar");
    private final ProgressBar progress = new ProgressBar();

    public RegisterView(AuthUseCase authUseCase) {
        this.authUseCase = authUseCase;

        addClassName("dengke-auth-page");
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        Image logo = new Image("/icons/dengkelog-mark.png", "Logo DengkeLog");
        logo.addClassName("dengke-brand-icon");
        Span dengke = new Span("Dengke");
        dengke.getStyle().set("color", "#FFFFFF");
        Span log = new Span("Log");
        log.getStyle().set("color", "#38BDF8");
        Span brandWord = new Span(dengke, log);
        brandWord.addClassName("dengke-brand-word");
        Div brandRow = new Div(logo, brandWord);
        brandRow.addClassName("dengke-brand");
        brandRow.getStyle().set("margin-bottom", "12px");

        H1 heroTitle = new H1("Registrasi Akun Pemancing");
        heroTitle.getStyle()
                .set("margin", "0 0 6px")
                .set("font-size", "1.8rem")
                .set("color", "#FFFFFF")
                .set("text-align", "center")
                .set("text-shadow", "0 1px 4px rgba(6, 27, 37, 0.45)");

        Paragraph heroSub = new Paragraph("Buat akun baru untuk menyimpan riwayat tangkapan dan dokumentasi foto di Danau Toba.");
        heroSub.getStyle()
                .set("margin", "0 0 20px")
                .set("font-size", "0.92rem")
                .set("color", "#F1F5F9")
                .set("text-align", "center")
                .set("max-width", "480px");

        Anchor loginTab = new Anchor("/login", "Masuk");
        loginTab.addClassName("dengke-auth-tab");
        loginTab.getElement().setAttribute("router-ignore", true);
        Span registerTab = new Span("Daftar Akun");
        registerTab.addClassNames("dengke-auth-tab", "dengke-auth-tab-active");
        Div tabs = new Div(loginTab, registerTab);
        tabs.addClassName("dengke-auth-tabs");

        H2 cardTitle = new H2("Buat akun baru");
        cardTitle.getStyle().set("margin", "6px 0 0").set("font-size", "1.2rem").set("align-self", "flex-start");
        Paragraph cardSub = new Paragraph("Akun baru otomatis terdaftar dengan peran USER.");
        cardSub.getStyle().set("margin", "0 0 6px").set("font-size", "0.84rem").set("color", "#475569").set("align-self", "flex-start");

        fullName.setWidthFull();
        fullName.setPlaceholder("Contoh: Togar Lumbantobing");
        fullName.setAutocomplete(Autocomplete.NAME);
        username.setWidthFull();
        username.setPlaceholder("Contoh: togar_balige");
        username.setAutocomplete(Autocomplete.USERNAME);
        password.setWidthFull();
        password.setPlaceholder("Minimal 8 karakter");
        password.setAutocomplete(Autocomplete.NEW_PASSWORD);
        submitButton.setWidthFull();
        submitButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.setWidthFull();
        progress.getElement().setAttribute("aria-label", "Memproses pendaftaran");

        VerticalLayout card = new VerticalLayout(tabs, cardTitle, cardSub,
                fullName, username, password, progress, submitButton);
        card.addClassName(GridStyles.AUTH_CARD);
        card.setWidth("440px");
        card.setMaxWidth("100%");
        card.setAlignItems(FlexComponent.Alignment.STRETCH);

        Paragraph contextStrip = new Paragraph("Validasi username unik • Password minimal 8 karakter • Sesi server HttpOnly");
        contextStrip.getStyle()
                .set("margin-top", "18px")
                .set("font-size", "0.8rem")
                .set("color", "#334155")
                .set("text-align", "center");

        VerticalLayout wrapper = new VerticalLayout(brandRow, heroTitle, heroSub, card, contextStrip);
        wrapper.setPadding(false);
        wrapper.setSpacing(false);
        wrapper.setAlignItems(FlexComponent.Alignment.CENTER);

        add(new Main(wrapper));

        submitButton.addClickListener(event -> doRegister());
    }

    private void doRegister() {
        progress.setVisible(true);
        submitButton.setEnabled(false);
        try {
            authUseCase.register(username.getValue(), fullName.getValue(), password.getValue());
            Notification notification = Notification.show("Registrasi berhasil. Silakan masuk.");
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            UI.getCurrent().getPage().setLocation("/login");
        } catch (DomainException ex) {
            Notification notification = Notification.show(ex.getMessage());
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            progress.setVisible(false);
            submitButton.setEnabled(true);
        }
    }
}
