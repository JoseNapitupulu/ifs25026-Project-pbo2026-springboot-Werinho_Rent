package org.delcom.werinho_rent.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.werinho_rent.adapter.presenter.RentalPresenter;
import org.delcom.werinho_rent.adapter.storage.FileStorage;
import org.delcom.werinho_rent.domain.entity.Role;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.entity.Vehicle;
import org.delcom.werinho_rent.domain.entity.VehicleSortOption;
import org.delcom.werinho_rent.domain.entity.VehicleType;
import org.delcom.werinho_rent.domain.entity.VehicleTypeFilter;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.repository.IUserRepository;
import org.delcom.werinho_rent.framework.auth.AuthSession;
import org.delcom.werinho_rent.usecase.RentalUseCase;
import org.delcom.werinho_rent.usecase.VehicleUseCase;

import java.time.LocalDate;
import java.util.List;

import static com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import static com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;

@Route(value = "vehicles", layout = MainLayout.class)
@PageTitle("Katalog Kendaraan - Werinho Rent")
public class VehicleView extends VerticalLayout {

    private final VehicleUseCase vehicleUseCase;
    private final RentalUseCase rentalUseCase;
    private final IUserRepository userRepository;
    private final FileStorage fileStorage;
    private final RentalPresenter presenter;

    private final User currentUser;
    private final Grid<Vehicle> grid = new Grid<>(Vehicle.class, false);
    private final TextField search = new TextField();
    private final ComboBox<VehicleTypeFilter> typeFilter = new ComboBox<>("Tipe");
    private final ComboBox<VehicleSortOption> sortOption = new ComboBox<>("Urutan");

    public VehicleView(VehicleUseCase vehicleUseCase, RentalUseCase rentalUseCase,
                       IUserRepository userRepository, FileStorage fileStorage,
                       RentalPresenter presenter) {
        this.vehicleUseCase = vehicleUseCase;
        this.rentalUseCase = rentalUseCase;
        this.userRepository = userRepository;
        this.fileStorage = fileStorage;
        this.presenter = presenter;
        this.currentUser = AuthSession.currentUser(userRepository);

        addClassName(GridStyles.PAGE);
        setPadding(true);
        setSpacing(true);
        setSizeFull();

        PageCard card = new PageCard("Katalog Kendaraan");
        card.setHeightFull();
        card.add(buildToolbar());
        configureGrid();
        card.add(grid);
        card.setFlexGrow(1, grid);
        add(card);

        refresh();
    }

    private HorizontalLayout buildToolbar() {
        search.setPlaceholder("Cari nama / brand / plat");
        search.setClearButtonVisible(true);
        search.addValueChangeListener(e -> refresh());

        typeFilter.setItems(VehicleTypeFilter.values());
        typeFilter.setItemLabelGenerator(VehicleTypeFilter::label);
        typeFilter.setValue(VehicleTypeFilter.ALL);
        typeFilter.addValueChangeListener(e -> refresh());

        sortOption.setItems(VehicleSortOption.values());
        sortOption.setItemLabelGenerator(VehicleSortOption::label);
        sortOption.setValue(VehicleSortOption.NEWEST_FIRST);
        sortOption.addValueChangeListener(e -> refresh());

        Button reload = new Button("Muat Ulang", e -> refresh());

        HorizontalLayout toolbar = new HorizontalLayout(search, typeFilter, sortOption, reload);
        toolbar.addClassName(GridStyles.TOOLBAR);
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);
        toolbar.setFlexGrow(1, search);

        if (isAdmin()) {
            Button addButton = new Button("Tambah Kendaraan", e -> openForm(null));
            addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            toolbar.add(addButton);
        }
        return toolbar;
    }

    private void configureGrid() {
        grid.addColumn(Vehicle::name).setHeader("Nama").setAutoWidth(true);
        grid.addColumn(v -> v.type().label()).setHeader("Tipe").setAutoWidth(true);
        grid.addColumn(v -> v.brand() == null ? "-" : v.brand()).setHeader("Brand").setAutoWidth(true);
        grid.addColumn(v -> v.plateNumber() == null ? "-" : v.plateNumber())
                .setHeader("Plat").setAutoWidth(true);
        grid.addColumn(v -> presenter.formatCurrency(v.pricePerDay()))
                .setHeader("Harga / Hari").setAutoWidth(true);
        grid.addComponentColumn(this::statusBadge).setHeader("Status").setAutoWidth(true);
        grid.addComponentColumn(this::actionsCell).setHeader("Aksi").setAutoWidth(true);
        grid.setWidthFull();
        grid.setHeightFull();
    }

    private Span statusBadge(Vehicle vehicle) {
        Span badge = new Span(vehicle.available() ? "Tersedia" : "Disewa");
        badge.getElement().getThemeList().add(vehicle.available() ? "badge success" : "badge error");
        return badge;
    }

    private HorizontalLayout actionsCell(Vehicle vehicle) {
        Button rent = new Button("Sewa", e -> openRentDialog(vehicle));
        rent.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
        rent.setEnabled(vehicle.available());

        HorizontalLayout actions = new HorizontalLayout(rent);
        if (isAdmin()) {
            Button edit = new Button("Edit", e -> openForm(vehicle));
            edit.addThemeVariants(ButtonVariant.LUMO_SMALL);
            Button delete = new Button("Hapus", e -> confirmDelete(vehicle));
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            actions.add(edit, delete);
        }
        return actions;
    }

    private void refresh() {
        List<Vehicle> items = vehicleUseCase.list(search.getValue(), typeFilter.getValue(),
                sortOption.getValue());
        grid.setItems(items);
    }

    private boolean isAdmin() {
        return currentUser != null && currentUser.role() == Role.ADMIN;
    }

    private void openForm(Vehicle existing) {
        Dialog dialog = new Dialog();
        dialog.setWidth("480px");

        TextField name = new TextField("Nama Kendaraan");
        ComboBox<VehicleType> type = new ComboBox<>("Tipe");
        type.setItems(VehicleType.values());
        type.setItemLabelGenerator(VehicleType::label);
        TextField brand = new TextField("Brand");
        TextField plate = new TextField("Nomor Plat");
        IntegerField price = new IntegerField("Harga per Hari (Rp)");
        price.setMin(1);
        Checkbox available = new Checkbox("Tersedia");
        available.setValue(existing == null || existing.available());
        ImageUploadField photo = new ImageUploadField(fileStorage,
                existing == null ? null : existing.photoPath());

        name.setWidthFull();
        type.setWidthFull();
        brand.setWidthFull();
        plate.setWidthFull();
        price.setWidthFull();

        if (existing != null) {
            name.setValue(existing.name());
            type.setValue(existing.type());
            brand.setValue(existing.brand() == null ? "" : existing.brand());
            plate.setValue(existing.plateNumber() == null ? "" : existing.plateNumber());
            price.setValue((int) existing.pricePerDay());
        }

        H4 header = new H4(existing == null ? "Tambah Kendaraan" : "Edit Kendaraan");
        header.addClassName(GridStyles.DIALOG_HEADER);
        header.getStyle().set("margin", "0");

        Button save = new Button("Simpan", e -> {
            try {
                long priceValue = price.getValue() == null ? 0 : price.getValue();
                if (existing == null) {
                    vehicleUseCase.create(name.getValue(), type.getValue(), brand.getValue(),
                            plate.getValue(), priceValue, photo.getValue());
                } else {
                    vehicleUseCase.update(existing.id(), name.getValue(), type.getValue(),
                            brand.getValue(), plate.getValue(), priceValue, available.getValue(),
                            photo.getValue());
                }
                Notification.show("Kendaraan tersimpan.");
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                notifyError(ex.getMessage());
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button cancel = new Button("Batal", e -> dialog.close());

        HorizontalLayout footer = new HorizontalLayout(cancel, save);
        footer.addClassName(GridStyles.DIALOG_FOOTER);
        footer.setWidthFull();
        footer.setJustifyContentMode(JustifyContentMode.END);

        dialog.add(new VerticalLayout(header, name, type, brand, plate, price, available, photo),
                footer);
        dialog.open();
    }

    private void openRentDialog(Vehicle vehicle) {
        Dialog dialog = new Dialog();
        dialog.setWidth("440px");

        Paragraph info = new Paragraph(vehicle.name() + " - "
                + presenter.formatCurrency(vehicle.pricePerDay()) + " / hari");
        DatePicker start = new DatePicker("Tanggal Mulai");
        DatePicker end = new DatePicker("Tanggal Selesai");
        start.setValue(LocalDate.now());
        end.setValue(LocalDate.now().plusDays(1));
        start.setWidthFull();
        end.setWidthFull();
        ImageUploadField proof = new ImageUploadField(fileStorage, null);

        H4 header = new H4("Sewa Kendaraan");
        header.addClassName(GridStyles.DIALOG_HEADER);
        header.getStyle().set("margin", "0");

        Button save = new Button("Sewa", e -> {
            try {
                rentalUseCase.create(currentUser, vehicle.id(), start.getValue(), end.getValue(),
                        proof.getValue());
                Notification.show("Penyewaan berhasil dibuat.");
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                notifyError(ex.getMessage());
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button cancel = new Button("Batal", e -> dialog.close());

        HorizontalLayout footer = new HorizontalLayout(cancel, save);
        footer.addClassName(GridStyles.DIALOG_FOOTER);
        footer.setWidthFull();
        footer.setJustifyContentMode(JustifyContentMode.END);

        dialog.add(new VerticalLayout(header, info, start, end, proof), footer);
        dialog.open();
    }

    private void confirmDelete(Vehicle vehicle) {
        Dialog dialog = new Dialog();
        dialog.add(new Paragraph("Hapus kendaraan \"" + vehicle.name() + "\"?"));
        Button yes = new Button("Hapus", e -> {
            try {
                vehicleUseCase.delete(vehicle.id());
                Notification.show("Kendaraan dihapus.");
                refresh();
            } catch (DomainException ex) {
                notifyError(ex.getMessage());
            }
            dialog.close();
        });
        yes.addThemeVariants(ButtonVariant.LUMO_ERROR);
        Button no = new Button("Batal", e -> dialog.close());
        HorizontalLayout footer = new HorizontalLayout(no, yes);
        footer.addClassName(GridStyles.DIALOG_FOOTER);
        footer.setJustifyContentMode(JustifyContentMode.END);
        footer.setWidthFull();
        dialog.add(footer);
        dialog.open();
    }

    private void notifyError(String message) {
        Notification notification = Notification.show(message);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
