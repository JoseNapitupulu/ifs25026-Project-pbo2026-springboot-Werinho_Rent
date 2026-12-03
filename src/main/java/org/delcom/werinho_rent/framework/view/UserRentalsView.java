package org.delcom.werinho_rent.framework.view;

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
import org.delcom.werinho_rent.adapter.presenter.RentalPresenter;
import org.delcom.werinho_rent.domain.entity.Rental;
import org.delcom.werinho_rent.domain.entity.RentalStatusFilter;
import org.delcom.werinho_rent.domain.entity.Role;
import org.delcom.werinho_rent.domain.entity.SortOption;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.repository.IUserRepository;
import org.delcom.werinho_rent.framework.auth.AuthSession;
import org.delcom.werinho_rent.usecase.RentalUseCase;
import org.delcom.werinho_rent.usecase.UserUseCase;

@Route(value = "user-rentals", layout = MainLayout.class)
@PageTitle("Transaksi Pengguna - Werinho Rent")
public class UserRentalsView extends VerticalLayout implements BeforeEnterObserver {

    private final UserUseCase userUseCase;
    private final RentalUseCase rentalUseCase;
    private final IUserRepository userRepository;
    private final RentalPresenter presenter;

    private final Grid<Rental> grid = new Grid<>(Rental.class, false);
    private final ComboBox<User> userSelect = new ComboBox<>("Pilih Pengguna");

    public UserRentalsView(UserUseCase userUseCase, RentalUseCase rentalUseCase,
                           IUserRepository userRepository, RentalPresenter presenter) {
        this.userUseCase = userUseCase;
        this.rentalUseCase = rentalUseCase;
        this.userRepository = userRepository;
        this.presenter = presenter;

        addClassName(GridStyles.PAGE);
        setPadding(true);
        setSpacing(true);
        setSizeFull();

        PageCard card = new PageCard("Transaksi Pengguna (Read-only)");
        card.setHeightFull();

        userSelect.setItems(userUseCase.listUsers());
        userSelect.setItemLabelGenerator(u -> u.username() + " (" + u.fullName() + ")");
        userSelect.addValueChangeListener(e -> loadRentals(e.getValue()));

        HorizontalLayout toolbar = new HorizontalLayout(userSelect);
        toolbar.addClassName(GridStyles.TOOLBAR);
        toolbar.setWidthFull();
        card.add(toolbar);

        configureGrid();
        card.add(grid);
        card.setFlexGrow(1, grid);
        add(card);
    }

    private void configureGrid() {
        grid.addColumn(Rental::id).setHeader("ID").setAutoWidth(true);
        grid.addColumn(Rental::vehicleName).setHeader("Kendaraan").setAutoWidth(true);
        grid.addColumn(r -> r.vehicleType().label()).setHeader("Tipe").setAutoWidth(true);
        grid.addColumn(r -> presenter.formatPeriod(r.startDate(), r.endDate()))
                .setHeader("Periode").setAutoWidth(true);
        grid.addColumn(r -> presenter.formatDuration(r.durationDays()))
                .setHeader("Durasi").setAutoWidth(true);
        grid.addColumn(r -> presenter.formatCurrency(r.totalPrice()))
                .setHeader("Total").setAutoWidth(true);
        grid.addColumn(r -> r.status().label()).setHeader("Status").setAutoWidth(true);
        grid.addComponentColumn(this::proofCell).setHeader("Bukti").setAutoWidth(true);
        grid.setWidthFull();
        grid.setHeightFull();
    }

    private com.vaadin.flow.component.Component proofCell(Rental rental) {
        if (rental.proofPath() == null || rental.proofPath().isBlank()) {
            return new Span("-");
        }
        Image thumbnail = new Image("/uploads/" + rental.proofPath(), "bukti");
        thumbnail.setHeight("40px");
        thumbnail.getStyle().set("cursor", "pointer").set("border-radius", "6px");
        thumbnail.addClickListener(e ->
                new ImagePreviewDialog("/uploads/" + rental.proofPath(), "Bukti Transaksi").open());
        return thumbnail;
    }

    private void loadRentals(User user) {
        if (user == null) {
            grid.setItems();
            return;
        }
        grid.setItems(rentalUseCase.listForUser(user.id(), null,
                RentalStatusFilter.ALL, SortOption.NEWEST_FIRST));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.currentUser(userRepository);
        if (user == null) {
            event.forwardTo(LoginView.class);
        } else if (user.role() != Role.ADMIN) {
            event.forwardTo(RentalView.class);
        }
    }
}
