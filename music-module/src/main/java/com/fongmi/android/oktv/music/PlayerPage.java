package com.fongmi.android.oktv.music;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import com.fongmi.vodplus.module.ModulePage;
import com.fongmi.vodplus.module.PageHost;
import com.fongmi.vodplus.module.content.ContentHost;
import com.fongmi.vodplus.module.content.MusicHost;

import org.json.JSONObject;

import java.util.Locale;

/** 自有声场播放层：详情供队列/音源，模块供歌词/图片呈现与特效。 */
final class PlayerPage implements ModulePage {
    private PageHost host;
    private MusicHost music;
    private TextView title, artist, toggle, time, lyrics;
    private SeekBar progress;
    private CubeWaveView wave;
    private boolean visible, dragging;
    private final Runnable tick = this::refresh;

    @Override public String title() { return "正在播放"; }

    @Override public View createView(PageHost page, Bundle state) {
        host = page;
        ContentHost content = page.content();
        LinearLayout body = new LinearLayout(page.context());
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(dp(20), dp(16), dp(20), dp(24));
        body.setBackgroundColor(Color.rgb(6, 43, 38));
        if (content == null) {
            body.addView(label("暂无播放内容", 20, true));
            body.addView(label("从音乐站源点歌将直达此处；首页仅从入口进入。", 14, false));
            return body;
        }
        music = content.music();
        wave = new CubeWaveView(page.context());
        body.addView(wave, -1, dp(300));
        title = label(content.title(), 22, true);
        title.setGravity(Gravity.CENTER);
        body.addView(title);
        artist = label("", 14, false);
        artist.setGravity(Gravity.CENTER);
        body.addView(artist);
        lyrics = label(lyricsOf(content), 14, false);
        lyrics.setGravity(Gravity.CENTER);
        lyrics.setMaxLines(4);
        body.addView(lyrics);
        progress = new SeekBar(page.context());
        progress.setMax(1000);
        body.addView(progress, -1, dp(48));
        time = label("0:00 / 0:00", 12, false);
        body.addView(time);
        progress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onStartTrackingTouch(SeekBar bar) { dragging = true; }
            @Override public void onProgressChanged(SeekBar bar, int value, boolean user) {
                if (user && music != null) time.setText(clock(music.duration() * value / 1000) + " / " + clock(music.duration()));
            }
            @Override public void onStopTrackingTouch(SeekBar bar) {
                if (music != null) music.seek(music.duration() * bar.getProgress() / 1000);
                dragging = false;
            }
        });
        LinearLayout controls = new LinearLayout(page.context());
        controls.setGravity(Gravity.CENTER);
        controls.addView(button("上一首", () -> { if (music != null) music.previous(); }));
        toggle = button("播放", () -> { if (music != null) music.toggle(); });
        controls.addView(toggle);
        controls.addView(button("下一首", () -> { if (music != null) music.next(); }));
        body.addView(controls, -1, dp(64));
        return body;
    }

    private String lyricsOf(ContentHost content) {
        try {
            JSONObject detail = content.detail();
            String value = detail == null ? "" : detail.optString("lyrics", "");
            return value.isEmpty() ? "歌词由模块匹配呈现" : value;
        } catch (Exception e) {
            return "歌词由模块匹配呈现";
        }
    }

    private TextView label(String value, int sp, boolean bold) {
        TextView view = new TextView(host.context());
        view.setText(value == null ? "" : value);
        view.setTextSize(sp);
        view.setTextColor(Color.rgb(216, 255, 240));
        if (bold) view.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        return view;
    }

    private TextView button(String value, Runnable action) {
        TextView view = label(value, 15, false);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(18), dp(10), dp(18), dp(10));
        view.setOnClickListener(v -> action.run());
        return view;
    }

    private void refresh() {
        if (!visible || music == null) return;
        if (!music.title().isEmpty()) title.setText(music.title());
        artist.setText(music.artist() == null ? "" : music.artist());
        toggle.setText(music.playing() ? "暂停" : "播放");
        wave.setAnimated(music.playing());
        long duration = music.duration(), position = music.position();
        progress.setEnabled(duration > 0);
        if (!dragging) {
            progress.setProgress(duration == 0 ? 0 : (int) (position * 1000 / duration));
            time.setText(clock(position) + " / " + clock(duration));
        }
        title.postDelayed(tick, 500);
    }

    private String clock(long millis) {
        return String.format(Locale.ROOT, "%d:%02d", millis / 60000, millis / 1000 % 60);
    }

    private int dp(int value) {
        return Math.round(host.context().getResources().getDisplayMetrics().density * value);
    }

    @Override public void onVisible() { if (music != null && !visible) { visible = true; refresh(); } }
    @Override public void onHidden() { visible = false; if (title != null) title.removeCallbacks(tick); }
    @Override public void destroy() { onHidden(); }

    /** clean-room 声场方块：薄荷青绿默认色调搭首页，播放起伏、暂停静止。 */
    static final class CubeWaveView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean animated;
        CubeWaveView(Context context) { super(context); }
        void setAnimated(boolean value) { animated = value; invalidate(); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth(), h = getHeight();
            canvas.drawColor(Color.rgb(6, 43, 38));
            double t = animated ? SystemClock.uptimeMillis() / 900.0 : 0;
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(Color.argb(92, 143, 242, 207));
            for (int i = 0; i < 2; i++) canvas.drawCircle(w * .5f, h * .34f, w * (.24f + i * .04f), paint);
            paint.setStyle(Paint.Style.FILL);
            int cols = 18, rows = 10;
            float tileW = w / (float) cols, tileH = tileW * .5f;
            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    float depth = (float) (Math.sin(col * .55 + t * 2) + Math.cos(row * .7 - t)) * tileH * .45f + tileH;
                    float x = col * tileW, y = h * .48f + row * tileH * .82f - depth;
                    Path top = new Path();
                    top.moveTo(x + tileW / 2, y); top.lineTo(x + tileW, y + tileH / 2);
                    top.lineTo(x + tileW / 2, y + tileH); top.lineTo(x, y + tileH / 2); top.close();
                    int shade = 60 + (int) (depth / tileH * 40);
                    paint.setColor(Color.rgb(11, Math.min(220, 74 + shade), 60));
                    canvas.drawPath(top, paint);
                }
            }
            if (animated) postInvalidateDelayed(50);
        }
    }
}
