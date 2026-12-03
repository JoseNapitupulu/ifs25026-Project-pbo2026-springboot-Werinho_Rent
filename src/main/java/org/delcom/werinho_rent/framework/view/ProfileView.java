package org.delcom.werinho_rent.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.werinho_rent.adapter.storage.FileStorage;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.repository.IUserRepository;
import org.delcom.werinho_rent.framework.auth.AuthSession;
import org.delcom.werinho_rent.usecase.UserUseCase;

import static com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil - Werinho Rent")
public class ProfileView extends VerticalLayout {

    private final UserUseCase userUseCase;
    private final IUserRepository userRepository;
    private final FileStorage fileStorage;

    private final User currentUser;
    private final TextField username = new TextField("Username");
    private final TextField fullName = new TextField("Nama Lengkap");
    private final PasswordField newPassword = new PasswordField("Password Baru");
    private final ProgressBar progress = new ProgressBar();
    private final ImageUploadField photo;

    public ProfileView(UserUseCase userUseCase, IUserRepository userRepository,
                       FileStorage fileStorage) {
        this.userUseCase = userUseCase;
        this.userRepository = userRepository;
        this.fileStorage = fileStorage;
        this.currentUser = AuthSession.currentUser(userRepository);
        this.photo = new ImageUploadField(fileStorage,
                currentUser == null ? null : currentUser.photoPath());

        addClassName(GridStyles.PAGE);
        setPadding(true);
        setSpacing(true);
        setSizeFull();

        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.setWidthFull();

        username.setValue(currentUser == null ? "" : currentUser.username());
        username.setReadOnly(true);
        fullName.setValue(currentUser == null ? "" : currentUser.fullName());
        username.setWidthFull();
        fullName.setWidthFull();
        newPassword.setWidthFull();

        PageCard accountCard = new PageCard("Pengaturan Akun");
        Button saveName = new Button("Simpan Nama", e -> saveName());
        saveName.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button savePassword = new Button("Ubah Password", e -> savePassword());
        savePassword.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        HorizontalLayout nameRow = new HorizontalLayout(fullName, saveName);
        nameRow.setWidthFull();
        nameRow.setAlignItems(Alignment.END);
        nameRow.setFlexGrow(1, fullName);
        HorizontalLayout passRow = new HorizontalLayout(newPassword, savePassword);
        passRow.setWidthFull();
        passRow.setAlignItems(Alignment.END);
        passRow.setFlexGrow(1, newPassword);
        accountCard.add(username, nameRow, passRow, progress);

        PageCard photoCard = new PageCard("Foto Profil");
        H4 hint = new H4("Unggah foto baru lalu klik Simpan Foto.");
        hint.getStyle().set("font-weight", "400").set("opacity", "0.8");
        Button savePhoto = new Button("Simpan Foto", e -> savePhoto());
        savePhoto.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        photoCard.add(hint, photo, savePhoto);

        add(accountCard, photoCard);
    }

    private void saveName() {
        try {
            userUseCase.updateFullName(currentUser.id(), fullName.getValue());
            Notification.show("Nama diperbarui.");
            getUI().ifPresent(ui -> ui.getPage().reload());
        } catch (DomainException ex) {
            notifyError(ex.getMessage());
        }
    }

    private void savePassword() {
        try {
            userUseCase.updatePassword(currentUser.id(), newPassword.getValue());
            newPassword.clear();
            Notification.show("Password diperbarui.");
        } catch (DomainException ex) {
            notifyError(ex.getMessage());
        }
    }

    private void savePhoto() {
        try {
            String path = photo.getValue();
            if (path == null || path.isBlank()) {
                notifyError("Belum ada foto yang diunggah.");
                return;
            }
            userUseCase.updatePhoto(currentUser.id(), path);
            Notification.show("Foto profil diperbarui.");
            getUI().ifPresent(ui -> ui.getPage().reload());
        } catch (DomainException ex) {
            notifyError(ex.getMessage());
        }
    }

    private void notifyError(String message) {
        Notification notification = Notification.show(message);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
