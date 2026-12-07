package org.delcom.werinho_rent.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.werinho_rent.adapter.presenter.RentalPresenter;
import org.delcom.werinho_rent.domain.entity.AiGeneratedRental;
import org.delcom.werinho_rent.domain.entity.Rental;
import org.delcom.werinho_rent.domain.entity.RentalStatus;
import org.delcom.werinho_rent.domain.entity.RentalStatusFilter;
import org.delcom.werinho_rent.domain.entity.Role;
import org.delcom.werinho_rent.domain.entity.SortOption;
import org.delcom.werinho_rent.domain.entity.User;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.repository.IUserRepository;
import org.delcom.werinho_rent.framework.auth.AuthSession;
import org.delcom.werinho_rent.usecase.RentalAiUseCase;
import org.delcom.werinho_rent.usecase.RentalSummary;
import org.delcom.werinho_rent.usecase.RentalUseCase;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import static com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Transaksi Rental - Werinho Rent")
public class RentalView extends VerticalLayout {

    private final RentalUseCase rentalUseCase;
    private final RentalAiUseCase rentalAiUseCase;
    private final IUserRepository userRepository;
    private final RentalPresenter presenter;

    private final User currentUser;
    private final Grid<Rental> grid = new Grid<>(Rental.class, false);
    private final HorizontalLayout summaryRow = new HorizontalLayout();
    private final TextField search = new TextField();
    private final ComboBox<RentalStatusFilter> statusFilter = new ComboBox<>("Status");
    private final ComboBox<SortOption> sortOption = new ComboBox<>("Urutan");

    public RentalView(RentalUseCase rentalUseCase, RentalAiUseCase rentalAiUseCase,
                      IUserRepository userRepository, RentalPresenter presenter) {
        this.rentalUseCase = rentalUseCase;
        this.rentalAiUseCase = rentalAiUseCase;
        this.userRepository = userRepository;
        this.presenter = presenter;
        this.currentUser = AuthSession.currentUser(userRepository);

        addClassName(GridStyles.PAGE);
        setPadding(true);
        setSpacing(true);
        setSizeFull();

        summaryRow.addClassName(GridStyles.SUMMARY_ROW);
        summaryRow.setWidthFull();

        PageCard card = new PageCard(isAdmin() ? "Semua Transaksi Rental" : "Transaksi Rental Saya");
        card.setHeightFull();
        card.add(summaryRow);
        card.add(buildToolbar());
        configureGrid();
        card.add(grid);
        card.setFlexGrow(1, grid);
        add(card);

        refresh();
    }

    private HorizontalLayout buildToolbar() {
        search.setPlaceholder("Cari kendaraan / penyewa / status");
        search.setClearButtonVisible(true);
        search.addValueChangeListener(e -> refresh());

        statusFilter.setItems(RentalStatusFilter.values());
        statusFilter.setItemLabelGenerator(RentalStatusFilter::label);
        statusFilter.setValue(RentalStatusFilter.ALL);
        statusFilter.addValueChangeListener(e -> refresh());

        sortOption.setItems(SortOption.values());
        sortOption.setItemLabelGenerator(SortOption::label);
        sortOption.setValue(SortOption.NEWEST_FIRST);
        sortOption.addValueChangeListener(e -> refresh());

        Button reload = new Button("Muat Ulang", e -> refresh());
        Button ai = new Button("Generate AI", e -> openAiDialog());
        ai.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(search, statusFilter, sortOption, reload, ai);
        toolbar.addClassName(GridStyles.TOOLBAR);
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);
        toolbar.setFlexGrow(1, search);
        return toolbar;
    }

    private void configureGrid() {
        grid.addColumn(Rental::id).setHeader("ID").setAutoWidth(true);
        grid.addColumn(Rental::vehicleName).setHeader("Kendaraan").setAutoWidth(true);
        grid.addColumn(r -> r.vehicleType().label()).setHeader("Tipe").setAutoWidth(true);
        grid.addColumn(Rental::username).setHeader("Penyewa").setAutoWidth(true);
        grid.addColumn(r -> presenter.formatPeriod(r.startDate(), r.endDate()))
                .setHeader("Periode").setAutoWidth(true);
        grid.addColumn(r -> presenter.formatDuration(r.durationDays()))
                .setHeader("Durasi").setAutoWidth(true);
        grid.addColumn(r -> presenter.formatCurrency(r.totalPrice()))
                .setHeader("Total").setAutoWidth(true);
        grid.addComponentColumn(this::statusBadge).setHeader("Status").setAutoWidth(true);
        grid.addComponentColumn(this::proofCell).setHeader("Bukti").setAutoWidth(true);
        grid.addComponentColumn(this::actionsCell).setHeader("Aksi").setAutoWidth(true);
        grid.setWidthFull();
        grid.setHeightFull();
    }

    private Span statusBadge(Rental rental) {
        Span badge = new Span(rental.status().label());
        String theme = switch (rental.status()) {
            case ACTIVE -> "badge success";
            case COMPLETED -> "badge";
            case CANCELLED -> "badge error";
        };
        badge.getElement().getThemeList().add(theme);
        return badge;
    }

    private HorizontalLayout proofCell(Rental rental) {
        if (rental.proofPath() == null || rental.proofPath().isBlank()) {
            return new HorizontalLayout(new Span("-"));
        }
        Image thumbnail = new Image("/uploads/" + rental.proofPath(), "bukti");
        thumbnail.setHeight("40px");
        thumbnail.getStyle().set("cursor", "pointer").set("border-radius", "6px");
        thumbnail.addClickListener(e ->
                new ImagePreviewDialog("/uploads/" + rental.proofPath(), "Bukti Transaksi").open());
        return new HorizontalLayout(thumbnail);
    }

    private HorizontalLayout actionsCell(Rental rental) {
        HorizontalLayout actions = new HorizontalLayout();
        boolean canModify = isAdmin() || (currentUser != null && rental.userId() == currentUser.id());
        if (canModify && rental.status() == RentalStatus.ACTIVE) {
            Button complete = new Button("Selesai", e -> changeStatus(rental, true));
            complete.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_SUCCESS);
            Button cancel = new Button("Batal", e -> changeStatus(rental, false));
            cancel.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
            actions.add(complete, cancel);
        } else {
            actions.add(new Span("-"));
        }
        return actions;
    }

    private void changeStatus(Rental rental, boolean complete) {
        try {
            if (complete) {
                rentalUseCase.complete(currentUser, rental.id());
            } else {
                rentalUseCase.cancel(currentUser, rental.id());
            }
            refresh();
        } catch (DomainException ex) {
            notifyError(ex.getMessage());
        }
    }

    private void refresh() {
        List<Rental> items = isAdmin()
                ? rentalUseCase.listAll(search.getValue(), statusFilter.getValue(), sortOption.getValue())
                : rentalUseCase.listForUser(currentUser == null ? -1 : currentUser.id(),
                        search.getValue(), statusFilter.getValue(), sortOption.getValue());
        grid.setItems(items);
        updateSummary(items);
    }

    private void updateSummary(List<Rental> items) {
        RentalSummary summary = rentalUseCase.summarize(items);
        summaryRow.removeAll();
        summaryRow.add(
                summaryCard("Total Transaksi", String.valueOf(summary.totalRentals())),
                summaryCard("Aktif", String.valueOf(summary.activeCount())),
                summaryCard("Selesai", String.valueOf(summary.completedCount())),
                summaryCard("Pemasukan", presenter.formatCurrency(summary.totalIncome())));
    }

    private VerticalLayout summaryCard(String label, String value) {
        Span labelSpan = new Span(label);
        labelSpan.getStyle().set("font-size", "0.8rem").set("opacity", "0.8");
        Span valueSpan = new Span(value);
        valueSpan.getStyle().set("font-weight", "700").set("font-size", "1.1rem");
        VerticalLayout card = new VerticalLayout(labelSpan, valueSpan);
        card.addClassName(GridStyles.SUMMARY_CARD);
        card.setPadding(true);
        card.setSpacing(false);
        return card;
    }

    private void openAiDialog() {
        Dialog dialog = new Dialog();
        dialog.setWidth("680px");

        TextArea prompt = new TextArea("Prompt");
        prompt.setPlaceholder("Contoh: Saya mau menyewa motor 3 hari untuk 2 orang");
        prompt.setWidthFull();
        prompt.setHeight("90px");

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.setWidthFull();

        Grid<AiGeneratedRental> preview = new Grid<>(AiGeneratedRental.class, false);
        preview.addColumn(AiGeneratedRental::vehicleName).setHeader("Kendaraan").setAutoWidth(true);
        preview.addColumn(a -> a.vehicleType() == null ? "-" : a.vehicleType().label())
                .setHeader("Tipe").setAutoWidth(true);
        preview.addColumn(a -> presenter.formatDuration(a.durationDays())).setHeader("Durasi").setAutoWidth(true);
        preview.addColumn(a -> presenter.formatCurrency(a.estimatedTotalPrice()))
                .setHeader("Estimasi").setAutoWidth(true);
        preview.addColumn(a -> a.notes() == null ? "-" : a.notes()).setHeader("Catatan").setAutoWidth(true);
        preview.setWidthFull();
        preview.setHeight("220px");

        H4 header = new H4("Rekomendasi Rental AI");
        header.addClassName(GridStyles.DIALOG_HEADER);
        header.getStyle().set("margin", "0");

        AtomicReference<List<AiGeneratedRental>> generated = new AtomicReference<>(List.of());

        Button process = new Button("Proses AI");
        process.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button save = new Button("Tambahkan ke Rental");
        save.setEnabled(false);
        Button close = new Button("Tutup", e -> dialog.close());

        UI ui = UI.getCurrent();
        dialog.addOpenedChangeListener(ev -> {
            if (!ev.isOpened() && ui != null) {
                ui.setPollInterval(-1);
            }
        });

        process.addClickListener(e -> {
            progress.setVisible(true);
            process.setEnabled(false);
            save.setEnabled(false);
            if (ui != null) {
                ui.setPollInterval(500);
            }
            String promptValue = prompt.getValue();
            new Thread(() -> {
                try {
                    List<AiGeneratedRental> items = rentalAiUseCase.generate(promptValue);
                    if (ui != null) {
                        ui.access(() -> {
                            generated.set(items);
                            preview.setItems(items);
                            preview.getDataProvider().refreshAll();
                            save.setEnabled(!items.isEmpty());
                            process.setEnabled(true);
                            progress.setVisible(false);
                            ui.setPollInterval(-1);
                            if (items.isEmpty()) {
                                Notification.show(
                                        "AI tidak menemukan rekomendasi yang cocok. Pastikan ada kendaraan tersedia di katalog.",
                                        4000, Notification.Position.TOP_CENTER);
                            }
                            ui.push();
                        });
                    }
                } catch (Exception ex) {
                    if (ui != null) {
                        ui.access(() -> {
                            progress.setVisible(false);
                            process.setEnabled(true);
                            ui.setPollInterval(-1);
                            notifyError(ex.getMessage());
                            ui.push();
                        });
                    }
                }
            }).start();
        });

        save.addClickListener(e -> {
            try {
                rentalAiUseCase.saveGenerated(currentUser, generated.get());
                Notification.show("Rekomendasi disimpan sebagai rental.");
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                notifyError(ex.getMessage());
            }
        });

        HorizontalLayout footer = new HorizontalLayout(process, close, save);
        footer.addClassName(GridStyles.DIALOG_FOOTER);
        footer.setWidthFull();
        footer.setJustifyContentMode(JustifyContentMode.END);

        VerticalLayout content = new VerticalLayout(header, new Paragraph("Beri tahu AI kebutuhan Anda."),
                prompt, progress, preview);
        content.setPadding(false);
        content.setWidthFull();

        dialog.add(content, footer);
        dialog.open();
    }

    private boolean isAdmin() {
        return currentUser != null && currentUser.role() == Role.ADMIN;
    }

    private void notifyError(String message) {
        Notification notification = Notification.show(message);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
