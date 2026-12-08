package org.delcom.werinho_rent.framework.view;

import com.vaadin.flow.component.page.LoadingIndicatorConfiguration;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

/**
 * Konfigurasi global loading indicator serta atribut HTML (lang & meta description)
 * untuk memenuhi standar aksesibilitas (Axe Core) dan SEO (Lighthouse).
 */
@Component
public class LoadingIndicatorInitListener implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.addIndexHtmlRequestListener(response -> {
            Document document = response.getDocument();
            Element html = document.selectFirst("html");
            if (html != null) {
                html.attr("lang", "id");
            }
            if (document.head().selectFirst("meta[name=description]") == null) {
                document.head().appendElement("meta")
                        .attr("name", "description")
                        .attr("content", "DengkeLog: Logbook Tangkapan Ikan Danau Toba dari Cerita Pemancing Berbasis AI.");
            }
        });

        event.getSource().addUIInitListener(uiInit -> {
            LoadingIndicatorConfiguration config =
                    uiInit.getUI().getLoadingIndicatorConfiguration();
            config.setFirstDelay(150);
            config.setSecondDelay(600);
            config.setThirdDelay(1500);
        });
    }
}
