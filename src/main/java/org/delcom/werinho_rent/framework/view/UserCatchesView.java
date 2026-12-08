package org.delcom.werinho_rent.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.werinho_rent.adapter.presenter.TangkapanPresenter;
import org.delcom.werinho_rent.domain.entity.MetodeFilter;
import org.delcom.werinho_rent.domain.entity.Role;
import org.delcom.werinho_rent.domain.entity.SortOption;
import org.delcom.werinho_rent.domain.entity.Tangkapan;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.repository.IUserRepository;
import org.delcom.werinho_rent.framework.auth.AuthSession;
import org.delcom.werinho_rent.usecase.TangkapanSummary;
import org.delcom.werinho_rent.usecase.TangkapanUseCase;
import org.delcom.werinho_rent.usecase.UserUseCase;

import java.util.List;

/**
 * Halaman khusus ADMIN untuk melihat logbook tangkapan pengguna lain secara read-only.
 */
@Route(value = "user-catches", layout = MainLayout.class)
@PageTitle("Tangkapan Pengguna - DengkeLog")
public class UserCatchesView extends VerticalLayout implements BeforeEnterObserver {

    private final UserUseCase userUseCase;
    private final TangkapanUseCase tangkapanUseCase;
    private final IUserRepository userRepository;
    private final TangkapanPresenter presenter;

    private final Grid<Tangkapan> grid = new Grid<>(Tangkapan.class, false);
    private final ComboBox<User> userSelect = new ComboBox<>("Pilih Pemancing");
    private final Span summaryBanner = new Span("Pilih pengguna untuk melihat logbook tangkapannya.");

    public UserCatchesView(UserUseCase userUseCase, TangkapanUseCase tangkapanUseCase,
                           IUserRepository userRepository, TangkapanPresenter presenter) {
        this.userUseCase = userUseCase;
        this.tangkapanUseCase = tangkapanUseCase;
        this.userRepository = userRepository;
        this.presenter = presenter;

        addClassName(GridStyles.PAGE);
        setPadding(true);
        setSpacing(true);
        setSizeFull();

        PageCard card = new PageCard("Logbook Tangkapan Pengguna (Read-only)");
        card.setHeightFull();

        userSelect.setItems(userUseCase.listUsers());
        userSelect.setItemLabelGenerator(u -> u.username() + " (" + u.fullName() + ")");
        userSelect.setWidth("320px");
        userSelect.addValueChangeListener(e -> loadCatches(e.getValue()));

        summaryBanner.getStyle().set("font-weight", "600").set("color", "#1e3a8a");

        HorizontalLayout toolbar = new HorizontalLayout(userSelect, summaryBanner);
        toolbar.addClassName(GridStyles.TOOLBAR);
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.BASELINE);
        card.add(toolbar);

        configureGrid();
        card.add(grid);
        card.setFlexGrow(1, grid);
        add(card);
    }

    private void configureGrid() {
        grid.addColumn(Tangkapan::id).setHeader("ID").setAutoWidth(true);
        grid.addColumn(Tangkapan::jenisIkan).setHeader("Jenis Ikan").setAutoWidth(true);
        grid.addColumn(t -> presenter.formatWeight(t.beratGram())).setHeader("Berat").setAutoWidth(true);
        grid.addColumn(t -> t.metode().label()).setHeader("Metode").setAutoWidth(true);
        grid.addColumn(Tangkapan::lokasi).setHeader("Lokasi").setAutoWidth(true);
        grid.addComponentColumn(this::photoCell).setHeader("Foto").setAutoWidth(true);
        grid.addColumn(t -> presenter.formatTimestamp(t.createdAt())).setHeader("Waktu").setAutoWidth(true);
        grid.setWidthFull();
        grid.setHeightFull();
    }

    private Component photoCell(Tangkapan tangkapan) {
        if (tangkapan.photoPath() == null || tangkapan.photoPath().isBlank()) {
            return new Span("-");
        }
        Image thumbnail = new Image("/uploads/" + tangkapan.photoPath(), tangkapan.jenisIkan());
        thumbnail.setHeight("40px");
        thumbnail.getStyle().set("cursor", "pointer").set("border-radius", "6px");
        thumbnail.addClickListener(e -> new ImagePreviewDialog(
                "/uploads/" + tangkapan.photoPath(),
                "Foto Tangkapan: " + tangkapan.jenisIkan()).open());
        return thumbnail;
    }

    private void loadCatches(User user) {
        if (user == null) {
            grid.setItems();
            summaryBanner.setText("Pilih pengguna untuk melihat logbook tangkapannya.");
            return;
        }
        List<Tangkapan> items = tangkapanUseCase.listForUser(
                user.id(), null, MetodeFilter.ALL, SortOption.NEWEST_FIRST);
        grid.setItems(items);
        TangkapanSummary summary = tangkapanUseCase.summarize(items);
        summaryBanner.setText(presenter.formatSummary(summary));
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
