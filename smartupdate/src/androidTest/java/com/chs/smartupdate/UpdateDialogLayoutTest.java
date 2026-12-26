package com.chs.smartupdate;

import android.content.Context;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.test.platform.app.InstrumentationRegistry;
import com.chs.smartupdate.view.UpdateDialog;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;

public class UpdateDialogLayoutTest {
    @Test public void longTextAndControls() throws Throwable {
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(new Runnable() {
            @Override public void run() {
                try { exercise(); } catch (Throwable t) { failure.set(t); }
            }
        });
        if (failure.get() != null) throw failure.get();
    }

    private void exercise() {
        Context target = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Context themed = new ContextThemeWrapper(target, R.style.UpdateAppDialog);
        UpdateDialog dialog = new UpdateDialog(themed, R.style.UpdateAppDialog);
        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 80; i++) longText.append("Update information line ").append(i).append('\n');
        dialog.setUpdateTitle("Update");
        dialog.setText(longText.toString());
        dialog.setOKBtnText("Upgrade");
        dialog.showCloseLLT(true);
        dialog.showIgnoreTextView(true);
        dialog.showProgressBar(true);
        dialog.setMax(100);
        dialog.setProgress(50);
        dialog.setCurrent("50");
        dialog.setTotal("100");
        View decor = dialog.getWindow().getDecorView();
        float density = target.getResources().getDisplayMetrics().density;
        int width = (int) (320 * density);
        int height = (int) (600 * density);
        decor.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, width, height);
        TextView content = dialog.findViewById(R.id.update_info_tv);
        ScrollView scroll = (ScrollView) content.getParent();
        assertTrue(scroll.getHeight() > 0);
        assertTrue(content.getHeight() > scroll.getHeight());
        scroll.scrollTo(0, content.getHeight());
        assertTrue(scroll.getScrollY() > 0);
        assertEquals(View.VISIBLE, dialog.findViewById(R.id.progressbarLayout).getVisibility());
        assertEquals(View.VISIBLE, dialog.findViewById(R.id.close_llt).getVisibility());
        final int[] clicks = new int[3];
        dialog.setCallBack(new UpdateDialog.CallBack() {
            @Override public void onIgnored(View view) { clicks[0]++; }
            @Override public void onOK(View view) { clicks[1]++; }
            @Override public void onClosed(View view) { clicks[2]++; }
        });
        dialog.findViewById(R.id.ok_btn).performClick();
        dialog.findViewById(R.id.ignore_tv).performClick();
        dialog.findViewById(R.id.close_iv).performClick();
        assertArrayEquals(new int[]{1, 1, 1}, clicks);
    }
}
