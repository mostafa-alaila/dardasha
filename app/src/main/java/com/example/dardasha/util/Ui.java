package com.example.dardasha.util;

import android.app.Activity;
import android.content.Intent;
import android.text.format.DateUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.dardasha.R;

import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

/* دوال صغيرة تستعملها أكثر من شاشة. */
public final class Ui {

    private Ui() { }

    // النص كما كتبه المستخدم بالضبط (لكلمة السر)
    public static String rawText(TextInputLayout layout) {
        EditText editText = layout.getEditText();
        return editText == null ? "" : editText.getText().toString();
    }

    public static String text(TextInputLayout layout) {
        return rawText(layout).trim();
    }

    public static void setText(TextInputLayout layout, String text) {
        EditText editText = layout.getEditText();
        if (editText != null) editText.setText(text);
    }

    // يعرض الخطأ تحت الحقل، أو يمسحه إذا كان الحقل صحيحاً
    public static boolean require(TextInputLayout layout, boolean ok, int errorText) {
        layout.setError(ok ? null : layout.getContext().getString(errorText));
        return ok;
    }

    public static boolean requireEmail(TextInputLayout layout) {
        return require(layout, Patterns.EMAIL_ADDRESS.matcher(text(layout)).matches(), R.string.error_email);
    }

    // أول حرف من الاسم، نعرضه داخل دائرة بدل الصورة
    public static String initial(String name) {
        if (name == null || name.isEmpty()) return "?";
        return name.substring(0, name.offsetByCodePoints(0, 1)).toUpperCase(Locale.ROOT);
    }

    // اليوم: الساعة فقط. قبل اليوم: التاريخ
    public static CharSequence time(long timestamp) {
        return DateUtils.formatSameDayTime(timestamp, System.currentTimeMillis(),
                java.text.DateFormat.SHORT, java.text.DateFormat.SHORT);
    }

    // يفتح شاشة ويغلق كل ما قبلها، حتى لا يرجع زر Back إلى شاشة الدخول
    public static void openAsRoot(Activity activity, Class<? extends Activity> screen) {
        Intent intent = new Intent(activity, screen);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }

    /*
     من أندرويد 15 يرسم التطبيق خلف شريط الساعة وأزرار التنقل.
     هنا نضيف مسافة حتى لا يختفي المحتوى تحتها أو تحت لوحة المفاتيح.
    */
    public static void applyInsets(View root, View top, View bottom) {
        int topPadding = top.getPaddingTop();
        int bottomPadding = bottom.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout()
                    | WindowInsetsCompat.Type.ime());
            top.setPadding(top.getPaddingLeft(), topPadding + bars.top,
                    top.getPaddingRight(), top.getPaddingBottom());
            bottom.setPadding(bottom.getPaddingLeft(), bottom.getPaddingTop(),
                    bottom.getPaddingRight(), bottomPadding + bars.bottom);
            return insets;
        });
    }
}
