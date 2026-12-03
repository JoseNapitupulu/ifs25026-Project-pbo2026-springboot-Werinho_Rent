package org.delcom.werinho_rent.framework.view;

import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import org.delcom.werinho_rent.adapter.storage.FileStorage;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Komponen unggah gambar sederhana: menyimpan ke FileStorage dan menampilkan pratinjau.
 */
public class ImageUploadField extends VerticalLayout {

    private final FileStorage storage;
    private final Image preview = new Image();
    private String value;

    public ImageUploadField(FileStorage storage, String existing) {
        this.storage = storage;
        this.value = existing;

        setPadding(false);
        setSpacing(true);

        Upload upload = new Upload();
        upload.setAcceptedFileTypes("image/*");
        upload.setMaxFileSize(5 * 1024 * 1024);
        upload.setAutoUpload(true);

        String[] pending = new String[1];
        upload.setReceiver((fileName, mimeType) -> {
            pending[0] = storage.newName(fileName);
            try {
                return storage.openOutputStream(pending[0]);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
        upload.addSucceededListener(event -> {
            value = pending[0];
            updatePreview();
        });
        upload.addFailedListener(event ->
                Notification.show("Gagal mengunggah: " + event.getReason()));

        preview.setMaxWidth("160px");
        preview.getStyle().set("border-radius", "8px");

        updatePreview();
        add(upload, preview);
    }

    public String getValue() {
        return value;
    }

    private void updatePreview() {
        boolean has = value != null && !value.isBlank();
        preview.setVisible(has);
        if (has) {
            preview.setSrc("/uploads/" + value);
        }
    }
}
