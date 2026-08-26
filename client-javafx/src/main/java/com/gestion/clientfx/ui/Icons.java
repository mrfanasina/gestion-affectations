package com.gestion.clientfx.ui;

import javafx.scene.paint.Color;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.materialdesign.MaterialDesign;

/**
 * Fabrique centralisée d'icônes Material Design pour les boutons.
 * Utilise Ikonli (ikonli-materialdesign) pour des icônes vectorielles nettes à toute taille.
 */
public final class Icons {

    private Icons() {
    }

    static final int ICON_SIZE = 18;

    static FontIcon add()           { return icon(MaterialDesign.MDI_PLUS, ICON_SIZE, Color.WHITE); }
    static FontIcon edit()          { return icon(MaterialDesign.MDI_PENCIL, ICON_SIZE, Color.web("#4F46E5")); }
    static FontIcon delete()        { return icon(MaterialDesign.MDI_DELETE, ICON_SIZE, Color.WHITE); }
    static FontIcon clear()         { return icon(MaterialDesign.MDI_CLOSE, ICON_SIZE, Color.web("#4F46E5")); }
    static FontIcon search()        { return icon(MaterialDesign.MDI_MAGNIFY, ICON_SIZE, Color.web("#4F46E5")); }
    static FontIcon refresh()       { return icon(MaterialDesign.MDI_REFRESH, ICON_SIZE, Color.web("#4F46E5")); }
    static FontIcon link()          { return icon(MaterialDesign.MDI_LINK_VARIANT, ICON_SIZE, Color.WHITE); }
    static FontIcon listAll()       { return icon(MaterialDesign.MDI_VIEW_LIST, ICON_SIZE, Color.web("#4F46E5")); }

    private static FontIcon icon(MaterialDesign code, int size, Color color) {
        FontIcon fi = new FontIcon(code);
        fi.setIconSize(size);
        fi.setIconColor(color);
        return fi;
    }
}
