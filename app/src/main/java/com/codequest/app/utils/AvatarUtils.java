package com.codequest.app.utils;

import android.content.Context;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;

public final class AvatarUtils {
    private AvatarUtils() {}

    public static File file(Context c) {
        return new File(c.getFilesDir(), "avatar_" + SessionManager.uid(c) + ".jpg");
    }

    /** Shows the saved profile photo if present, otherwise the user's initial. */
    public static void apply(Context c, ImageView image, TextView initial, String name) {
        File f = file(c);
        if (f.exists()) {
            image.setImageURI(null);
            image.setImageURI(Uri.fromFile(f));
            initial.setVisibility(View.GONE);
        } else {
            image.setImageDrawable(null);
            String n = name == null ? "" : name.trim();
            initial.setText(n.isEmpty() ? "?" : n.substring(0, 1).toUpperCase());
            initial.setVisibility(View.VISIBLE);
        }
    }
}
