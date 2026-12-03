package org.delcom.werinho_rent.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import static com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import static com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;

/**
 * Modal preview gambar dengan toggle zoom (1.0x <-> 1.8x) dan tombol kontrol di kanan footer.
 */
public class ImagePreviewDialog extends Dialog {

    private static final String ZOOM_IN = "1.8";
    private static final String ZOOM_OUT = "1.0";

    public ImagePreviewDialog(String src, String alt) {
        setWidth("80vw");
        setMaxWidth("900px");

        boolean[] zoomed = {false};
        Image image = new Image(src, alt == null ? "preview" : alt);
        image.setMaxWidth("100%");
        image.getStyle().set("transition", "transform .2s ease");
        image.getStyle().set("cursor", "zoom-in");
        image.getElement().setAttribute("tabindex", "0");

        H4 header = new H4(alt == null ? "Pratinjau Gambar" : alt);
        header.getStyle().set("margin", "0");
        header.addClassName(GridStyles.DIALOG_HEADER);

        image.addClickListener(event -> {
            zoomed[0] = !zoomed[0];
            image.getStyle().set("transform",
                    "scale(" + (zoomed[0] ? ZOOM_IN : ZOOM_OUT) + ")");
        });

        VerticalLayout body = new VerticalLayout(image);
        body.setPadding(false);
        body.setWidthFull();
        body.getStyle().set("overflow", "auto");
        body.getStyle().set("max-height", "60vh");
        body.setAlignItems(Alignment.CENTER);

        Button zoomOut = new Button("Perkecil", e -> {
            zoomed[0] = false;
            image.getStyle().set("transform", "scale(" + ZOOM_OUT + ")");
        });
        Button zoomIn = new Button("Perbesar", e -> {
            zoomed[0] = true;
            image.getStyle().set("transform", "scale(" + ZOOM_IN + ")");
        });
        Button close = new Button("Tutup", e -> close());

        HorizontalLayout footer = new HorizontalLayout(zoomOut, zoomIn, close);
        footer.addClassName(GridStyles.DIALOG_FOOTER);
        footer.setWidthFull();
        footer.setJustifyContentMode(JustifyContentMode.END);

        add(header, body, footer);
    }
}
