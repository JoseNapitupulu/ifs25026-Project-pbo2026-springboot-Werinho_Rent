package org.delcom.werinho_rent.framework.view;

import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

/**
 * Kartu konten halaman.
 */
public class PageCard extends VerticalLayout {

    public PageCard(String title) {
        addClassName(GridStyles.CARD);
        setPadding(true);
        setSpacing(true);
        setWidthFull();
        if (title != null && !title.isBlank()) {
            H3 heading = new H3(title);
            heading.getStyle().set("margin-top", "0");
            add(heading);
        }
    }
}
