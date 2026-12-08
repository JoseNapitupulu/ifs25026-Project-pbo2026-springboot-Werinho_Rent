package org.delcom.werinho_rent.framework.view;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Paragraph;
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
import com.vaadin.flow.router.RouterLink;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.framework.auth.AuthSession;
import org.delcom.werinho_rent.usecase.AuthUseCase;

@Route("login")
@PageTitle("Masuk - DengkeLog")
public class LoginView extends VerticalLayout {

    private final AuthUseCase authUseCase;

    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final Button submitButton = new Button("Masuk");
    private final ProgressBar progress = new ProgressBar();

    public LoginView(AuthUseCase authUseCase) {
        this.authUseCase = authUseCase;

        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        H1 title = new H1("DengkeLog");
        title.getStyle().set("margin", "0");

        username.setWidthFull();
        username.setAutocomplete(Autocomplete.USERNAME);
        password.setWidthFull();
        password.setAutocomplete(Autocomplete.CURRENT_PASSWORD);
        submitButton.setWidthFull();
        submitButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submitButton.setId("login-submit");

        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.setWidthFull();
        progress.getElement().setAttribute("aria-label", "Memproses login");

        VerticalLayout card = new VerticalLayout(title,
                new Paragraph("Logbook Tangkapan Ikan Danau Toba"),
                username, password, progress, submitButton,
                new Paragraph(new RouterLink("Belum punya akun? Daftar di sini", RegisterView.class)));
        card.addClassName(GridStyles.AUTH_CARD);
        card.setWidth("360px");
        card.setAlignItems(FlexComponent.Alignment.CENTER);

        Main main = new Main(card);
        add(main);

        submitButton.addClickListener(event -> doLogin());
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        bindInputId(username, "login-username");
        bindInputId(password, "login-password");
    }

    private void bindInputId(com.vaadin.flow.component.Component field, String targetId) {
        field.getElement().executeJs(
                "const input = this.inputElement;"
                        + "if (input) {"
                        + "  const oldId = input.id;"
                        + "  input.id = $0;"
                        + "  const lbl = (oldId ? this.querySelector('label[for=\"' + oldId + '\"]') : null) || this.querySelector('label');"
                        + "  if (lbl) { lbl.setAttribute('for', $0); }"
                        + "}",
                targetId);
    }

    private void doLogin() {
        progress.setVisible(true);
        submitButton.setEnabled(false);
        try {
            User user = authUseCase.login(username.getValue(), password.getValue());
            AuthSession.login(user);
            UI.getCurrent().navigate(TangkapanView.class);
        } catch (DomainException ex) {
            Notification notification = Notification.show(ex.getMessage());
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            progress.setVisible(false);
            submitButton.setEnabled(true);
        }
    }
}
