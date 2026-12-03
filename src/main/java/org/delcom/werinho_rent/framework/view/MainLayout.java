package org.delcom.werinho_rent.framework.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.contextmenu.SubMenu;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.RouterLink;
import org.delcom.werinho_rent.domain.entity.Role;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.repository.IUserRepository;
import org.delcom.werinho_rent.framework.auth.AuthSession;

import static com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;

/**
 * Layout utama: sidebar navigasi + menu avatar (Profil / Keluar) + guard login global.
 */
public class MainLayout extends AppLayout implements BeforeEnterObserver {

    private final IUserRepository userRepository;
    private final HorizontalLayout userArea = new HorizontalLayout();
    private final RouterLink usersLink = new RouterLink("Pengguna", UsersView.class);
    private final RouterLink userRentalsLink = new RouterLink("Transaksi Pengguna", UserRentalsView.class);

    public MainLayout(IUserRepository userRepository) {
        this.userRepository = userRepository;

        setPrimarySection(Section.DRAWER);
        setDrawerOpened(false);
        addToDrawer(buildDrawer());

        DrawerToggle toggle = new DrawerToggle();
        H2 brand = new H2("Werinho Rent");
        brand.getStyle().set("margin", "0").set("font-size", "1.2rem");
        userArea.setAlignItems(Alignment.CENTER);
        userArea.getStyle().set("margin-left", "auto").set("padding-right", "12px");
        addToNavbar(toggle, brand, userArea);
    }

    private VerticalLayout buildDrawer() {
        VerticalLayout nav = new VerticalLayout();
        nav.setSpacing(false);
        nav.setPadding(true);
        nav.add(new RouterLink("Transaksi Rental", RentalView.class));
        nav.add(new RouterLink("Katalog Kendaraan", VehicleView.class));
        nav.add(usersLink);
        nav.add(userRentalsLink);
        return nav;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.currentUser(userRepository);
        if (user == null) {
            event.forwardTo(LoginView.class);
            return;
        }
        boolean admin = user.role() == Role.ADMIN;
        usersLink.setVisible(admin);
        userRentalsLink.setVisible(admin);
        renderUserArea(user);
    }

    private void renderUserArea(User user) {
        userArea.removeAll();
        Avatar avatar = new Avatar(user.fullName());
        avatar.setAbbreviation(initials(user.fullName()));
        if (user.photoPath() != null && !user.photoPath().isBlank()) {
            avatar.setImage("/uploads/" + user.photoPath());
        }
        MenuBar menuBar = new MenuBar();
        MenuItem item = menuBar.addItem(avatar);
        SubMenu subMenu = item.getSubMenu();
        subMenu.addItem("Profil", e -> getUI().ifPresent(ui -> ui.navigate(ProfileView.class)));
        subMenu.addItem("Keluar", e -> {
            AuthSession.logout();
            getUI().ifPresent(ui -> ui.navigate(LoginView.class));
        });
        userArea.add(menuBar);
    }

    private String initials(String name) {
        if (name == null || name.isBlank()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        StringBuilder initials = new StringBuilder();
        for (int i = 0; i < parts.length && i < 2; i++) {
            initials.append(Character.toUpperCase(parts[i].charAt(0)));
        }
        return initials.toString();
    }
}
