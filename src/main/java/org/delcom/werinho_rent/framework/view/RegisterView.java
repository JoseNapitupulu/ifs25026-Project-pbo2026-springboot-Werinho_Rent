package org.delcom.werinho_rent.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.repository.IUserRepository;
import org.delcom.werinho_rent.framework.auth.AuthSession;
import org.delcom.werinho_rent.usecase.AuthUseCase;

@Route("register")
@PageTitle("Daftar - Werinho Rent")
public class RegisterView extends VerticalLayout implements BeforeEnterObserver {

    private final AuthUseCase authUseCase;
    private final IUserRepository userRepository;

    private final TextField fullName = new TextField("Nama Lengkap");
    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final Button submitButton = new Button("Daftar");
    private final ProgressBar progress = new ProgressBar();

    public RegisterView(AuthUseCase authUseCase, IUserRepository userRepository) {
        this.authUseCase = authUseCase;
        this.userRepository = userRepository;

        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        H1 title = new H1("Daftar Akun");
        title.getStyle().set("margin", "0");

        fullName.setWidthFull();
        username.setWidthFull();
        password.setWidthFull();
        submitButton.setWidthFull();
        submitButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.setWidthFull();

        VerticalLayout card = new VerticalLayout(title, new Paragraph("Buat akun Werinho Rent baru"),
                fullName, username, password, progress, submitButton,
                new Paragraph(new RouterLink("Sudah punya akun? Masuk", LoginView.class)));
        card.addClassName(GridStyles.AUTH_CARD);
        card.setWidth("360px");
        card.setAlignItems(FlexComponent.Alignment.CENTER);

        add(card);

        submitButton.addClickListener(event -> doRegister());
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(userRepository) != null) {
            event.forwardTo(RentalView.class);
        }
    }

    private void doRegister() {
        progress.setVisible(true);
        submitButton.setEnabled(false);
        try {
            authUseCase.register(username.getValue(), fullName.getValue(), password.getValue());
            Notification notification = Notification.show("Registrasi berhasil. Silakan masuk.");
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            UI.getCurrent().navigate(LoginView.class);
        } catch (DomainException ex) {
            Notification notification = Notification.show(ex.getMessage());
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
        } finally {
            progress.setVisible(false);
            submitButton.setEnabled(true);
        }
    }
}
