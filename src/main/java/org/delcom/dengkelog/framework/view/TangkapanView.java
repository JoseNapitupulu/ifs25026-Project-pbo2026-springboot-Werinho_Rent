package org.delcom.dengkelog.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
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

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.delcom.dengkelog.adapter.presenter.TangkapanPresenter;
import org.delcom.dengkelog.adapter.storage.FileStorage;
import org.delcom.dengkelog.domain.entity.AiGeneratedTangkapan;
import org.delcom.dengkelog.domain.entity.MetodeFilter;
import org.delcom.dengkelog.domain.entity.MetodeTangkap;
import org.delcom.dengkelog.domain.entity.SortOption;
import org.delcom.dengkelog.domain.entity.Tangkapan;
import org.delcom.dengkelog.domain.entity.User;
import org.delcom.dengkelog.domain.exception.DomainException;
import org.delcom.dengkelog.domain.repository.IUserRepository;
import org.delcom.dengkelog.framework.auth.AuthSession;
import org.delcom.dengkelog.usecase.TangkapanAiUseCase;
import org.delcom.dengkelog.usecase.TangkapanSummary;
import org.delcom.dengkelog.usecase.TangkapanUseCase;

/**
 * Halaman utama DengkeLog: kartu ringkasan, pencarian/filter/urutan, grid tangkapan,
 * tambah/ubah/hapus catatan, preview foto zoom, dan Generate AI dari cerita pemancing.
 */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Logbook Tangkapan - DengkeLog")
public class TangkapanView extends VerticalLayout {

    private final TangkapanUseCase tangkapanUseCase;
    private final TangkapanAiUseCase tangkapanAiUseCase;
    private final FileStorage fileStorage;
    private final TangkapanPresenter presenter;

    private final User currentUser;
    private final Grid<Tangkapan> grid = new Grid<>(Tangkapan.class, false);
    private final HorizontalLayout summaryRow = new HorizontalLayout();
    private final TextField search = new TextField();
    private final ComboBox<MetodeFilter> metodeFilter = new ComboBox<>("Metode");
    private final ComboBox<SortOption> sortOption = new ComboBox<>("Urutan");

    public TangkapanView(TangkapanUseCase tangkapanUseCase, TangkapanAiUseCase tangkapanAiUseCase,
                         FileStorage fileStorage, IUserRepository userRepository,
                         TangkapanPresenter presenter) {
        this.tangkapanUseCase = tangkapanUseCase;
        this.tangkapanAiUseCase = tangkapanAiUseCase;
        this.fileStorage = fileStorage;
        this.presenter = presenter;
        this.currentUser = AuthSession.currentUser(userRepository);

        addClassName(GridStyles.PAGE);
        setPadding(true);
        setSpacing(true);
        setSizeFull();

        summaryRow.addClassName(GridStyles.SUMMARY_ROW);
        summaryRow.setWidthFull();

        VerticalLayout hero = buildHeroBanner();

        PageCard card = new PageCard("Daftar Catatan Tangkapan");
        card.setHeightFull();
        card.add(buildToolbar());
        configureGrid();
        card.add(grid);
        card.setFlexGrow(1, grid);
        add(hero, summaryRow, card);
        setFlexGrow(1, card);

        refresh();
    }

    private VerticalLayout buildHeroBanner() {
        Paragraph eyebrow = new Paragraph("Perairan Danau Toba • Balige, Samosir, Parapat, Silalahi");
        eyebrow.addClassName("dengke-hero-eyebrow");

        H1 title = new H1("Logbook Tangkapan Ikan");
        title.addClassName("dengke-hero-title");

        Paragraph subtitle = new Paragraph(
                "Rekam hasil pancing, jaring, dan bubu secara manual atau ubah cerita lapangan Anda menjadi data terstruktur.");
        subtitle.addClassName("dengke-hero-sub");

        VerticalLayout titleBlock = new VerticalLayout(eyebrow, title, subtitle);
        titleBlock.setPadding(false);
        titleBlock.setSpacing(false);

        Button aiBtn = new Button("Generate AI", e -> openAiDialog(""));
        aiBtn.addClassName("dengke-hero-btn-ghost");

        Button addBtn = new Button("Catat Tangkapan", e -> openFormDialog(null));
        addBtn.addClassName("dengke-hero-btn-sky");

        HorizontalLayout actions = new HorizontalLayout(aiBtn, addBtn);
        actions.setAlignItems(Alignment.CENTER);
        actions.getStyle().set("flex-wrap", "wrap");

        HorizontalLayout topRow = new HorizontalLayout(titleBlock, actions);
        topRow.setWidthFull();
        topRow.setJustifyContentMode(JustifyContentMode.BETWEEN);
        topRow.setAlignItems(Alignment.CENTER);
        topRow.getStyle().set("flex-wrap", "wrap").set("gap", "16px");

        TextField quickStory = new TextField();
        quickStory.setPlaceholder(
                "Ceritakan tangkapan hari ini... mis. Pagi di Dermaga Balige dapat dua mujair 300g dan ikan mas sekilo");
        quickStory.setWidthFull();
        quickStory.addClassName("dengke-hero-ai-input");

        Button extractBtn = new Button("Ekstrak Cerita AI", e -> openAiDialog(quickStory.getValue()));
        extractBtn.addClassName("dengke-hero-btn-white");

        HorizontalLayout aiBar = new HorizontalLayout(quickStory, extractBtn);
        aiBar.addClassName("dengke-hero-ai-bar");
        aiBar.setFlexGrow(1, quickStory);

        VerticalLayout hero = new VerticalLayout(topRow, aiBar);
        hero.addClassName("dengke-hero");
        hero.setSpacing(true);
        return hero;
    }

    private HorizontalLayout buildToolbar() {
        search.setPlaceholder("Cari jenis ikan atau lokasi...");
        search.setClearButtonVisible(true);
        search.addValueChangeListener(e -> refresh());

        metodeFilter.setItems(MetodeFilter.values());
        metodeFilter.setItemLabelGenerator(MetodeFilter::label);
        metodeFilter.setValue(MetodeFilter.ALL);
        metodeFilter.addValueChangeListener(e -> refresh());

        sortOption.setItems(SortOption.values());
        sortOption.setItemLabelGenerator(SortOption::label);
        sortOption.setValue(SortOption.NEWEST_FIRST);
        sortOption.addValueChangeListener(e -> refresh());

        Button addBtn = new Button("Tambah Tangkapan", e -> openFormDialog(null));
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button aiBtn = new Button("Generate AI", e -> openAiDialog(""));
        aiBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS);

        HorizontalLayout toolbar = new HorizontalLayout(search, metodeFilter, sortOption, addBtn, aiBtn);
        toolbar.addClassName(GridStyles.TOOLBAR);
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);
        toolbar.setFlexGrow(1, search);
        return toolbar;
    }

    private void configureGrid() {
        grid.addColumn(Tangkapan::id).setHeader("ID").setAutoWidth(true);
        grid.addColumn(Tangkapan::jenisIkan).setHeader("Jenis Ikan").setAutoWidth(true);
        grid.addColumn(t -> presenter.formatWeight(t.beratGram())).setHeader("Berat").setAutoWidth(true);
        grid.addComponentColumn(this::metodeBadge).setHeader("Metode").setAutoWidth(true);
        grid.addColumn(Tangkapan::lokasi).setHeader("Lokasi").setAutoWidth(true);
        grid.addComponentColumn(this::photoCell).setHeader("Foto").setAutoWidth(true);
        grid.addColumn(t -> presenter.formatTimestamp(t.createdAt())).setHeader("Waktu").setAutoWidth(true);
        grid.addComponentColumn(this::actionsCell).setHeader("Aksi").setAutoWidth(true);
        grid.setWidthFull();
        grid.setHeightFull();
    }

    private Span metodeBadge(Tangkapan tangkapan) {
        Span badge = new Span(tangkapan.metode().label());
        String theme = switch (tangkapan.metode()) {
            case PANCING -> "badge success";
            case JARING -> "badge";
            case BUBU -> "badge contrast";
        };
        badge.getElement().getThemeList().add(theme);
        return badge;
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

    private HorizontalLayout actionsCell(Tangkapan tangkapan) {
        Button edit = new Button("Ubah", e -> openFormDialog(tangkapan));
        edit.addThemeVariants(ButtonVariant.LUMO_SMALL);

        Button delete = new Button("Hapus", e -> openDeleteDialog(tangkapan));
        delete.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);

        return new HorizontalLayout(edit, delete);
    }

    private void refresh() {
        if (currentUser == null) {
            return;
        }
        List<Tangkapan> items = tangkapanUseCase.listForUser(
                currentUser.id(),
                search.getValue(),
                metodeFilter.getValue(),
                sortOption.getValue());
        grid.setItems(items);
        renderSummary(tangkapanUseCase.summarize(items));
    }

    private void renderSummary(TangkapanSummary summary) {
        summaryRow.removeAll();
        String metodeBreakdown = String.format("Pancing %d • Jaring %d • Bubu %d",
                summary.pancingCount(), summary.jaringCount(), summary.bubuCount());
        String terberatValue = summary.terberat() == null
                ? "-"
                : summary.terberat().jenisIkan() + " (" + presenter.formatKg(summary.terberat().beratGram()) + ")";

        summaryRow.add(
                summaryCard("Total Catatan", summary.totalCount() + " ekor", metodeBreakdown),
                summaryCard("Total Berat", presenter.formatKg(summary.totalBeratGram()),
                        presenter.formatSummary(summary)),
                summaryCard("Rata-rata Berat", presenter.formatKg(summary.rataRataBeratGram()), "per ekor"),
                summaryCard("Tangkapan Terberat", terberatValue, "Rekor pada daftar saat ini"));
    }

    private VerticalLayout summaryCard(String label, String value, String subtitle) {
        Span lbl = new Span(label);
        lbl.addClassName("summary-label");
        Span val = new Span(value);
        val.addClassName("summary-value");
        Span sub = new Span(subtitle);
        sub.addClassName("summary-sub");

        VerticalLayout box = new VerticalLayout(lbl, val, sub);
        box.addClassName(GridStyles.SUMMARY_CARD);
        box.setPadding(false);
        box.setSpacing(false);
        box.getStyle().set("gap", "4px");
        return box;
    }

    private void openFormDialog(Tangkapan existing) {
        boolean isEdit = existing != null;
        Dialog dialog = new Dialog();
        dialog.setWidth("480px");

        H4 header = new H4(isEdit ? "Ubah Catatan Tangkapan" : "Tambah Catatan Tangkapan");
        header.getStyle().set("margin", "0");
        header.addClassName(GridStyles.DIALOG_HEADER);

        TextField jenisField = new TextField("Jenis Ikan");
        jenisField.setPlaceholder("Contoh: Ikan Mas, Mujair, Pora-pora");
        jenisField.setWidthFull();

        TextField beratField = new TextField("Berat (gram)");
        beratField.setPlaceholder("Contoh: 1250 (maksimal 30000)");
        beratField.setWidthFull();

        ComboBox<MetodeTangkap> metodeField = new ComboBox<>("Metode Tangkap");
        metodeField.setItems(MetodeTangkap.values());
        metodeField.setItemLabelGenerator(MetodeTangkap::label);
        metodeField.setValue(MetodeTangkap.PANCING);
        metodeField.setWidthFull();

        TextField lokasiField = new TextField("Lokasi di Danau Toba");
        lokasiField.setPlaceholder("Contoh: Dermaga Balige, Lumban Silintong");
        lokasiField.setWidthFull();

        ImageUploadField photoField = new ImageUploadField(fileStorage,
                isEdit ? existing.photoPath() : null);

        if (isEdit) {
            jenisField.setValue(existing.jenisIkan());
            beratField.setValue(String.valueOf(existing.beratGram()));
            metodeField.setValue(existing.metode());
            lokasiField.setValue(existing.lokasi());
        }

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.setWidthFull();

        VerticalLayout body = new VerticalLayout(
                jenisField, beratField, metodeField, lokasiField,
                new Span("Foto Ikan (opsional)"), photoField, progress);
        body.setWidthFull();

        Button cancel = new Button("Batal", e -> dialog.close());
        Button save = new Button(isEdit ? "Simpan Perubahan" : "Simpan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            progress.setVisible(true);
            save.setEnabled(false);
            try {
                long beratGram = tangkapanUseCase.parseBeratGram(beratField.getValue());
                if (isEdit) {
                    tangkapanUseCase.update(currentUser.id(), existing.id(),
                            jenisField.getValue(), beratGram, metodeField.getValue(),
                            lokasiField.getValue(), photoField.getValue());
                    notifySuccess("Catatan tangkapan diperbarui.");
                } else {
                    tangkapanUseCase.add(currentUser.id(),
                            jenisField.getValue(), beratGram, metodeField.getValue(),
                            lokasiField.getValue(), photoField.getValue());
                    notifySuccess("Catatan tangkapan ditambahkan.");
                }
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                notifyError(ex.getMessage());
            } finally {
                progress.setVisible(false);
                save.setEnabled(true);
            }
        });

        HorizontalLayout footer = new HorizontalLayout(cancel, save);
        footer.addClassName(GridStyles.DIALOG_FOOTER);
        footer.setWidthFull();
        footer.setJustifyContentMode(JustifyContentMode.END);

        dialog.add(header, body, footer);
        dialog.open();
    }

    private void openDeleteDialog(Tangkapan tangkapan) {
        Dialog dialog = new Dialog();
        dialog.setWidth("420px");

        H4 header = new H4("Konfirmasi Hapus");
        header.getStyle().set("margin", "0");
        header.addClassName(GridStyles.DIALOG_HEADER);

        Paragraph message = new Paragraph("Hapus catatan \"" + presenter.formatRow(tangkapan) + "\"?");
        VerticalLayout body = new VerticalLayout(message);

        Button cancel = new Button("Batal", e -> dialog.close());
        Button confirm = new Button("Hapus", e -> {
            try {
                tangkapanUseCase.delete(currentUser.id(), tangkapan.id());
                notifySuccess("Catatan tangkapan dihapus.");
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                notifyError(ex.getMessage());
            }
        });
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);

        HorizontalLayout footer = new HorizontalLayout(cancel, confirm);
        footer.addClassName(GridStyles.DIALOG_FOOTER);
        footer.setWidthFull();
        footer.setJustifyContentMode(JustifyContentMode.END);

        dialog.add(header, body, footer);
        dialog.open();
    }

    private void openAiDialog(String initialStory) {
        Dialog dialog = new Dialog();
        dialog.setWidth("680px");
        dialog.setMaxWidth("92vw");

        H4 header = new H4("Generate Catatan Tangkapan dari Cerita (AI)");
        header.getStyle().set("margin", "0");
        header.addClassName(GridStyles.DIALOG_HEADER);

        TextArea promptArea = new TextArea("Ceritakan hasil memancing Anda hari ini");
        promptArea.setWidthFull();
        promptArea.setMinHeight("110px");
        promptArea.setPlaceholder(
                "Contoh: Pagi tadi mancing di dermaga Balige, dapat dua ikan mujair sekitar 300 gram "
                        + "dan satu ikan mas hampir sekilo. Sorenya pasang bubu di Lumban Silintong, "
                        + "dapat pora-pora setengah kilo.");
        if (initialStory != null && !initialStory.isBlank()) {
            promptArea.setValue(initialStory.trim());
        }

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.setWidthFull();

        Span statusText = new Span();
        statusText.getStyle().set("font-size", "0.85rem").set("opacity", "0.8");

        Grid<AiGeneratedTangkapan> previewGrid = new Grid<>(AiGeneratedTangkapan.class, false);
        previewGrid.addColumn(AiGeneratedTangkapan::jenisIkan).setHeader("Jenis Ikan").setAutoWidth(true);
        previewGrid.addColumn(item -> presenter.formatWeight(item.beratGram()))
                .setHeader("Berat").setAutoWidth(true);
        previewGrid.addColumn(item -> item.metode().label()).setHeader("Metode").setAutoWidth(true);
        previewGrid.addColumn(AiGeneratedTangkapan::lokasi).setHeader("Lokasi").setAutoWidth(true);
        previewGrid.setWidthFull();
        previewGrid.setHeight("220px");
        previewGrid.setVisible(false);

        @SuppressWarnings("unchecked")
        List<AiGeneratedTangkapan>[] latestPreview = new List[1];

        Button cancelBtn = new Button("Tutup", e -> dialog.close());
        Button saveAllBtn = new Button("Simpan Semua");
        saveAllBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        saveAllBtn.setEnabled(false);

        Button generateBtn = new Button("Proses Cerita dengan AI");
        generateBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        generateBtn.addClickListener(e -> {
            String prompt = promptArea.getValue();
            UI ui = UI.getCurrent();
            progress.setVisible(true);
            statusText.setText("AI sedang membaca cerita dan menyusun catatan tangkapan...");
            generateBtn.setEnabled(false);
            saveAllBtn.setEnabled(false);

            CompletableFuture.runAsync(() -> {
                try {
                    List<AiGeneratedTangkapan> result = tangkapanAiUseCase.generatePreview(prompt);
                    ui.access(() -> {
                        latestPreview[0] = result;
                        previewGrid.setItems(result);
                        previewGrid.setVisible(true);
                        statusText.setText("Ditemukan " + result.size()
                                + " catatan tangkapan. Periksa lalu klik Simpan Semua.");
                        saveAllBtn.setEnabled(true);
                        progress.setVisible(false);
                        generateBtn.setEnabled(true);
                    });
                } catch (Exception ex) {
                    ui.access(() -> {
                        statusText.setText("");
                        notifyError(ex.getMessage());
                        progress.setVisible(false);
                        generateBtn.setEnabled(true);
                    });
                }
            });
        });

        saveAllBtn.addClickListener(e -> {
            try {
                List<Tangkapan> saved = tangkapanAiUseCase.saveAll(currentUser.id(), latestPreview[0]);
                notifySuccess(saved.size() + " catatan tangkapan berhasil disimpan.");
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                notifyError(ex.getMessage());
            }
        });

        VerticalLayout body = new VerticalLayout(promptArea, progress, statusText, previewGrid);
        body.setWidthFull();

        HorizontalLayout footer = new HorizontalLayout(cancelBtn, generateBtn, saveAllBtn);
        footer.addClassName(GridStyles.DIALOG_FOOTER);
        footer.setWidthFull();
        footer.setJustifyContentMode(JustifyContentMode.END);

        dialog.add(header, body, footer);
        dialog.open();
    }

    private void notifySuccess(String message) {
        Notification notification = Notification.show(message);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void notifyError(String message) {
        Notification notification = Notification.show(message);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
