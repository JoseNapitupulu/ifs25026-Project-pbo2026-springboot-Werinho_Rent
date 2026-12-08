package org.delcom.werinho_rent.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.werinho_rent.domain.entity.Role;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.repository.IUserRepository;
import org.delcom.werinho_rent.framework.auth.AuthSession;
import org.delcom.werinho_rent.usecase.UserUseCase;

@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna - DengkeLog")
public class UsersView extends VerticalLayout implements BeforeEnterObserver {

    private final UserUseCase userUseCase;
    private final IUserRepository userRepository;
    private final Grid<User> grid = new Grid<>(User.class, false);

    public UsersView(UserUseCase userUseCase, IUserRepository userRepository) {
        this.userUseCase = userUseCase;
        this.userRepository = userRepository;

        addClassName(GridStyles.PAGE);
        setPadding(true);
        setSpacing(true);
        setSizeFull();

        PageCard card = new PageCard("Daftar Pengguna");
        card.setHeightFull();

        grid.addColumn(User::id).setHeader("ID").setAutoWidth(true);
        grid.addColumn(User::username).setHeader("Username").setAutoWidth(true);
        grid.addColumn(User::fullName).setHeader("Nama Lengkap").setAutoWidth(true);
        grid.addColumn(u -> u.role().name()).setHeader("Role").setAutoWidth(true);
        grid.addComponentColumn(this::photoCell).setHeader("Foto").setAutoWidth(true);
        grid.setWidthFull();
        grid.setHeightFull();

        card.add(grid);
        card.setFlexGrow(1, grid);
        add(card);

        grid.setItems(userUseCase.listUsers());
    }

    private com.vaadin.flow.component.Component photoCell(User user) {
        if (user.photoPath() == null || user.photoPath().isBlank()) {
            return new Span("-");
        }
        Image image = new Image("/uploads/" + user.photoPath(), "foto");
        image.setHeight("40px");
        image.getStyle().set("border-radius", "50%");
        return image;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.currentUser(userRepository);
        if (user == null) {
            event.getUI().getPage().setLocation("/login");
        } else if (user.role() != Role.ADMIN) {
            event.forwardTo(TangkapanView.class);
        }
    }
}
