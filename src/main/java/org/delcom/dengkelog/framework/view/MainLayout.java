package org.delcom.dengkelog.framework.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.contextmenu.SubMenu;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.RouterLink;

import static com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;

import org.delcom.dengkelog.domain.entity.Role;
import org.delcom.dengkelog.domain.entity.User;
import org.delcom.dengkelog.domain.repository.IUserRepository;
import org.delcom.dengkelog.framework.auth.AuthSession;

/**
 * Layout utama DengkeLog: sidebar navigasi + menu avatar (Profil / Keluar) + guard login global.
 */
public class MainLayout extends AppLayout implements BeforeEnterObserver {

    private static final String NAV_LINK_CLASS = "dengke-nav-link";

    private final IUserRepository userRepository;
    private final HorizontalLayout userArea = new HorizontalLayout();
    private final Span adminSectionLabel = new Span("Administrasi");
    private final RouterLink usersLink = new RouterLink("Daftar Pengguna", UsersView.class);
    private final RouterLink userCatchesLink = new RouterLink("Tangkapan Pengguna", UserCatchesView.class);

    public MainLayout(IUserRepository userRepository) {
        this.userRepository = userRepository;

        setPrimarySection(Section.DRAWER);
        setDrawerOpened(true);
        addToDrawer(buildDrawer());

        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel("Buka menu navigasi");
        Div navbarBrand = buildBrand(false);
        userArea.setAlignItems(Alignment.CENTER);
        userArea.getStyle().set("margin-left", "auto").set("padding-right", "16px");
        addToNavbar(toggle, navbarBrand, userArea);
    }

    private Div buildBrand(boolean lightTone) {
        Image mark = new Image("/icons/dengkelog-mark.png", "Logo DengkeLog");
        mark.addClassName("dengke-brand-icon");

        Span dengke = new Span("Dengke");
        Span log = new Span("Log");
        log.addClassName(lightTone ? "dengke-brand-accent-light" : "dengke-brand-accent");
        Span wordmark = new Span(dengke, log);
        wordmark.addClassName(lightTone ? "dengke-brand-word-light" : "dengke-brand-word");

        Div brand = new Div(mark, wordmark);
        brand.addClassName("dengke-brand");
        return brand;
    }

    private VerticalLayout buildDrawer() {
        Div drawerHeader = new Div(buildBrand(true));
        drawerHeader.getStyle()
                .set("padding", "14px 18px")
                .set("border-bottom", "1px solid rgba(255, 255, 255, 0.10)")
                .set("width", "100%")
                .set("box-sizing", "border-box");

        Span mainSectionLabel = new Span("Menu Utama");
        mainSectionLabel.addClassName("dengke-nav-section");
        adminSectionLabel.addClassName("dengke-nav-section");
        adminSectionLabel.getStyle().set("margin-top", "12px");

        RouterLink logbookLink = new RouterLink("Logbook Tangkapan", TangkapanView.class);
        RouterLink profileLink = new RouterLink("Profil Akun", ProfileView.class);
        logbookLink.addClassName(NAV_LINK_CLASS);
        profileLink.addClassName(NAV_LINK_CLASS);
        usersLink.addClassName(NAV_LINK_CLASS);
        userCatchesLink.addClassName(NAV_LINK_CLASS);

        VerticalLayout links = new VerticalLayout(
                mainSectionLabel, logbookLink, profileLink,
                adminSectionLabel, usersLink, userCatchesLink);
        links.setSpacing(false);
        links.setPadding(true);
        links.getStyle().set("gap", "4px");

        VerticalLayout nav = new VerticalLayout(drawerHeader, links);
        nav.setSpacing(false);
        nav.setPadding(false);
        nav.setSizeFull();
        return nav;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.currentUser(userRepository);
        if (user == null) {
            event.getUI().getPage().setLocation("/login");
            return;
        }
        boolean admin = user.role() == Role.ADMIN;
        adminSectionLabel.setVisible(admin);
        usersLink.setVisible(admin);
        userCatchesLink.setVisible(admin);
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
            getUI().ifPresent(ui -> ui.getPage().setLocation("/login"));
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
