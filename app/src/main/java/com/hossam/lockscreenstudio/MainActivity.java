package com.hossam.lockscreenstudio;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int REQUEST_PICK_IMAGE = 1001;
    private static final int REQUEST_SAVE_IMAGE = 1002;
    private static final int WALLPAPER_WIDTH = 1080;
    private static final int WALLPAPER_HEIGHT = 2400;

    private final int[][] palettes = new int[][] {
            { Color.rgb(15, 31, 56), Color.rgb(50, 90, 130) },
            { Color.rgb(44, 12, 24), Color.rgb(176, 47, 58) },
            { Color.rgb(25, 20, 55), Color.rgb(104, 69, 145) },
            { Color.rgb(18, 21, 26), Color.rgb(82, 89, 101) },
            { Color.rgb(20, 56, 51), Color.rgb(65, 139, 117) }
    };
    private final String[] paletteNames = { "Midnight", "Crimson", "Violet", "Graphite", "Emerald" };

    private int selectedPalette = 0;
    private int dimAmount = 12;
    private Bitmap photoBitmap;
    private LockPreviewView previewView;
    private TextView photoStatus;
    private LinearLayout paletteRow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(11, 13, 18));
        getWindow().setNavigationBarColor(Color.rgb(11, 13, 18));
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildScreen();
    }

    private void buildScreen() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(Color.rgb(11, 13, 18));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(18), dp(20), dp(28));
        scrollView.addView(page, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout topLine = new LinearLayout(this);
        topLine.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = text("LOCKSCREEN STUDIO", 12, Color.rgb(229, 232, 239), true);
        brand.setLetterSpacing(0.16f);
        topLine.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        TextView model = text("RMX2061", 10, Color.rgb(160, 166, 180), true);
        model.setPadding(dp(10), dp(6), dp(10), dp(6));
        model.setBackground(roundBg(Color.rgb(28, 32, 42), dp(20), Color.rgb(52, 58, 72)));
        topLine.addView(model);
        page.addView(topLine);

        addSpace(page, 22);
        page.addView(text("Make your lock screen\nfeel like yours.", 30,
                Color.rgb(246, 247, 250), true));
        addSpace(page, 7);
        page.addView(text("A wallpaper designer tuned for your Realme 6 Pro.", 14,
                Color.rgb(157, 164, 178), false));
        addSpace(page, 20);

        TextView previewLabel = text("LIVE DESIGN PREVIEW", 10, Color.rgb(160, 166, 180), true);
        previewLabel.setLetterSpacing(0.14f);
        page.addView(previewLabel);
        addSpace(page, 9);

        FrameLayout previewFrame = new FrameLayout(this);
        previewFrame.setBackground(roundBg(Color.rgb(19, 23, 32), dp(24), Color.rgb(43, 49, 62)));
        previewFrame.setPadding(dp(8), dp(8), dp(8), dp(8));
        previewView = new LockPreviewView(this);
        previewFrame.addView(previewView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(430), Gravity.CENTER));
        page.addView(previewFrame, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(446)));

        addSpace(page, 9);
        TextView previewNote = text("Clock shown here is a preview. Realme UI keeps control of the actual clock and notifications.",
                11, Color.rgb(143, 151, 167), false);
        previewNote.setGravity(Gravity.CENTER);
        page.addView(previewNote);

        addSpace(page, 25);
        addSectionHeader(page, "01", "BACKGROUND");
        addSpace(page, 12);

        LinearLayout photoRow = new LinearLayout(this);
        photoRow.setOrientation(LinearLayout.HORIZONTAL);
        Button choosePhoto = makeButton("Choose a photo", true);
        choosePhoto.setOnClickListener(v -> pickPhoto());
        photoRow.addView(choosePhoto, new LinearLayout.LayoutParams(0, dp(48), 1));
        View gap = new View(this);
        photoRow.addView(gap, new LinearLayout.LayoutParams(dp(10), 1));
        Button reset = makeButton("Reset", false);
        reset.setOnClickListener(v -> {
            photoBitmap = null;
            selectedPalette = 0;
            dimAmount = 12;
            previewView.invalidate();
            if (paletteRow != null) refreshPaletteSelection(paletteRow);
            updatePhotoStatus();
            Toast.makeText(this, "Design reset", Toast.LENGTH_SHORT).show();
        });
        photoRow.addView(reset, new LinearLayout.LayoutParams(dp(96), dp(48)));
        page.addView(photoRow);

        addSpace(page, 9);
        photoStatus = text("Using the Midnight gradient", 12, Color.rgb(157, 164, 178), false);
        page.addView(photoStatus);

        addSpace(page, 20);
        page.addView(text("Gradient presets", 14, Color.rgb(235, 237, 242), true));
        addSpace(page, 10);
        paletteRow = new LinearLayout(this);
        paletteRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < palettes.length; i++) {
            final int index = i;
            LinearLayout chip = new LinearLayout(this);
            chip.setOrientation(LinearLayout.VERTICAL);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(3), dp(3), dp(3), dp(3));
            GradientDrawable swatch = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    palettes[i]);
            swatch.setCornerRadius(dp(13));
            View colorView = new View(this);
            colorView.setBackground(swatch);
            chip.addView(colorView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(38)));
            TextView name = text(paletteNames[i], 10, Color.rgb(174, 181, 194), false);
            name.setGravity(Gravity.CENTER);
            chip.addView(name, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(23)));
            chip.setBackground(roundBg(Color.TRANSPARENT, dp(15),
                    i == selectedPalette ? Color.rgb(230, 91, 79) : Color.TRANSPARENT));
            chip.setOnClickListener(v -> {
                selectedPalette = index;
                photoBitmap = null;
                refreshPaletteSelection(paletteRow);
                updatePhotoStatus();
                previewView.invalidate();
            });
            LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            if (i > 0) chipParams.setMargins(dp(5), 0, 0, 0);
            paletteRow.addView(chip, chipParams);
        }
        page.addView(paletteRow);

        addSpace(page, 20);
        LinearLayout dimTitle = new LinearLayout(this);
        dimTitle.setGravity(Gravity.CENTER_VERTICAL);
        dimTitle.addView(text("Background dimming", 14, Color.rgb(235, 237, 242), true),
                new LinearLayout.LayoutParams(0, -2, 1));
        TextView dimValue = text(dimAmount + "%", 12, Color.rgb(230, 112, 99), true);
        dimTitle.addView(dimValue);
        page.addView(dimTitle);

        SeekBar dimSeek = new SeekBar(this);
        dimSeek.setMax(55);
        dimSeek.setProgress(dimAmount);
        dimSeek.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.rgb(230, 91, 79)));
        dimSeek.setThumbTintList(android.content.res.ColorStateList.valueOf(Color.rgb(245, 125, 109)));
        dimSeek.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(57, 63, 76)));
        dimSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                dimAmount = progress;
                dimValue.setText(progress + "%");
                previewView.invalidate();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        page.addView(dimSeek);

        addSpace(page, 24);
        Button apply = makeButton("Apply to lock screen", true);
        apply.setTextSize(15);
        apply.setOnClickListener(v -> applyWallpaper());
        page.addView(apply, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(54)));
        addSpace(page, 9);
        Button export = makeButton("Export wallpaper image", false);
        export.setOnClickListener(v -> exportWallpaper());
        page.addView(export, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));

        addSpace(page, 24);
        LinearLayout infoCard = new LinearLayout(this);
        infoCard.setOrientation(LinearLayout.VERTICAL);
        infoCard.setPadding(dp(15), dp(15), dp(15), dp(15));
        infoCard.setBackground(roundBg(Color.rgb(20, 24, 33), dp(18), Color.rgb(43, 49, 62)));
        infoCard.addView(text("WHAT CAN BE CUSTOMIZED", 10, Color.rgb(230, 112, 99), true));
        addSpace(infoCard, 10);
        infoCard.addView(text("✓  Lock-screen background and its look\n✓  Your own photo or a color gradient\n✓  Wallpaper brightness / dimming\n\nThe system clock, notification cards and unlock animation remain native. Realme UI 2.0 does not expose third-party clock-style controls.",
                12, Color.rgb(190, 196, 207), false));
        page.addView(infoCard);

        addSpace(page, 14);
        Button settings = makeButton("Open Android lock-screen settings", false);
        settings.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS));
            } catch (ActivityNotFoundException e) {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        });
        page.addView(settings, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));

        addSpace(page, 20);
        TextView footer = text("DESIGNED FOR REALME 6 PRO  •  1080 × 2400", 9,
                Color.rgb(105, 113, 129), true);
        footer.setGravity(Gravity.CENTER);
        footer.setLetterSpacing(0.08f);
        page.addView(footer);

        setContentView(scrollView);
    }

    private void refreshPaletteSelection(LinearLayout row) {
        for (int i = 0; i < row.getChildCount(); i++) {
            View child = row.getChildAt(i);
            child.setBackground(roundBg(Color.TRANSPARENT, dp(15),
                    i == selectedPalette ? Color.rgb(230, 91, 79) : Color.TRANSPARENT));
        }
    }

    private void updatePhotoStatus() {
        if (photoStatus == null) return;
        if (photoBitmap != null) {
            photoStatus.setText("Custom photo selected • gradients are paused");
        } else {
            photoStatus.setText("Using the " + paletteNames[selectedPalette] + " gradient");
        }
    }

    private void pickPhoto() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        try {
            startActivityForResult(intent, REQUEST_PICK_IMAGE);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No image picker is available on this device", Toast.LENGTH_LONG).show();
        }
    }

    private void applyWallpaper() {
        try {
            Bitmap wallpaper = buildWallpaperBitmap();
            WallpaperManager manager = WallpaperManager.getInstance(this);
            manager.setBitmap(wallpaper, null, false, WallpaperManager.FLAG_LOCK);
            Toast.makeText(this, "Lock-screen wallpaper applied", Toast.LENGTH_LONG).show();
            wallpaper.recycle();
        } catch (SecurityException e) {
            Toast.makeText(this, "Android denied wallpaper access. Check system restrictions and try again.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Could not apply wallpaper: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void exportWallpaper() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/jpeg");
        intent.putExtra(Intent.EXTRA_TITLE, "Lockscreen-Studio.jpg");
        try {
            startActivityForResult(intent, REQUEST_SAVE_IMAGE);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No file picker is available on this device", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == REQUEST_PICK_IMAGE) {
            try {
                photoBitmap = decodeScaledBitmap(uri);
                updatePhotoStatus();
                previewView.invalidate();
                Toast.makeText(this, "Photo loaded into the preview", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Could not open that image", Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == REQUEST_SAVE_IMAGE) {
            try (OutputStream output = getContentResolver().openOutputStream(uri)) {
                if (output == null) throw new IllegalStateException("Could not open the selected file");
                Bitmap bitmap = buildWallpaperBitmap();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, output);
                bitmap.recycle();
                Toast.makeText(this, "Wallpaper exported", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private Bitmap decodeScaledBitmap(Uri uri) throws Exception {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream stream = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(stream, null, bounds);
        }
        int sample = 1;
        while ((bounds.outWidth / sample) > 2160 || (bounds.outHeight / sample) > 4800) {
            sample *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        try (InputStream stream = getContentResolver().openInputStream(uri)) {
            Bitmap bitmap = BitmapFactory.decodeStream(stream, null, options);
            if (bitmap == null) throw new IllegalArgumentException("Unsupported image");
            return bitmap;
        }
    }

    private Bitmap buildWallpaperBitmap() {
        Bitmap output = Bitmap.createBitmap(WALLPAPER_WIDTH, WALLPAPER_HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        RectF target = new RectF(0, 0, WALLPAPER_WIDTH, WALLPAPER_HEIGHT);
        drawBackground(canvas, target, paint);
        if (dimAmount > 0) {
            paint.setShader(null);
            paint.setColor(Color.argb(Math.round(dimAmount / 100f * 255f), 0, 0, 0));
            canvas.drawRect(target, paint);
        }
        return output;
    }

    private void drawBackground(Canvas canvas, RectF target, Paint paint) {
        if (photoBitmap != null) {
            drawBitmapCover(canvas, photoBitmap, target, paint);
        } else {
            int[] colors = palettes[selectedPalette];
            paint.setShader(new LinearGradient(target.left, target.top, target.right,
                    target.bottom, colors[0], colors[1], Shader.TileMode.CLAMP));
            canvas.drawRect(target, paint);
            paint.setShader(null);
        }
    }

    private void drawBitmapCover(Canvas canvas, Bitmap bitmap, RectF destination, Paint paint) {
        float sourceRatio = bitmap.getWidth() / (float) bitmap.getHeight();
        float targetRatio = destination.width() / destination.height();
        Rect source;
        if (sourceRatio > targetRatio) {
            int cropWidth = Math.max(1, Math.round(bitmap.getHeight() * targetRatio));
            int left = (bitmap.getWidth() - cropWidth) / 2;
            source = new Rect(left, 0, left + cropWidth, bitmap.getHeight());
        } else {
            int cropHeight = Math.max(1, Math.round(bitmap.getWidth() / targetRatio));
            int top = (bitmap.getHeight() - cropHeight) / 2;
            source = new Rect(0, top, bitmap.getWidth(), top + cropHeight);
        }
        paint.setShader(null);
        paint.setColor(Color.WHITE);
        canvas.drawBitmap(bitmap, source, destination, paint);
    }

    private void addSectionHeader(LinearLayout parent, String number, String title) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView numberView = text(number, 11, Color.rgb(230, 112, 99), true);
        numberView.setPadding(dp(8), dp(5), dp(8), dp(5));
        numberView.setBackground(roundBg(Color.rgb(53, 31, 35), dp(8), Color.TRANSPARENT));
        row.addView(numberView);
        TextView titleView = text("  " + title, 12, Color.rgb(224, 228, 236), true);
        titleView.setLetterSpacing(0.13f);
        row.addView(titleView);
        parent.addView(row);
    }

    private Button makeButton(String label, boolean primary) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(13);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setTextColor(primary ? Color.WHITE : Color.rgb(222, 226, 234));
        button.setPadding(dp(12), 0, dp(12), 0);
        button.setBackground(roundBg(primary ? Color.rgb(213, 78, 70) : Color.rgb(27, 32, 42),
                dp(14), primary ? Color.rgb(213, 78, 70) : Color.rgb(58, 65, 80)));
        return button;
    }

    private TextView text(String value, int size, int color, boolean medium) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(Typeface.create(medium ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        view.setIncludeFontPadding(true);
        return view;
    }

    private void addSpace(LinearLayout parent, int heightDp) {
        View space = new View(this);
        parent.addView(space, new LinearLayout.LayoutParams(1, dp(heightDp)));
    }

    private GradientDrawable roundBg(int fill, int radius, int stroke) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(radius);
        if (stroke != Color.TRANSPARENT) drawable.setStroke(dp(1), stroke);
        return drawable;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private class LockPreviewView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        LockPreviewView(Activity context) {
            super(context);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float deviceHeight = getHeight() - dp(4);
            float deviceWidth = Math.min(getWidth() - dp(22), deviceHeight * 0.45f);
            float left = (getWidth() - deviceWidth) / 2f;
            float top = (getHeight() - deviceHeight) / 2f;
            RectF device = new RectF(left, top, left + deviceWidth, top + deviceHeight);
            float radius = dp(25);

            paint.setColor(Color.rgb(5, 7, 10));
            paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(device, radius, radius, paint);

            int save = canvas.save();
            Path clip = new Path();
            clip.addRoundRect(device, radius, radius, Path.Direction.CW);
            canvas.clipPath(clip);
            RectF screen = new RectF(device.left + dp(2), device.top + dp(2),
                    device.right - dp(2), device.bottom - dp(2));
            drawBackground(canvas, screen, paint);
            if (dimAmount > 0) {
                paint.setShader(null);
                paint.setColor(Color.argb(Math.round(dimAmount / 100f * 255f), 0, 0, 0));
                canvas.drawRect(screen, paint);
            }

            // Punch-hole camera hint for the Realme 6 Pro's upper-left display area.
            paint.setColor(Color.rgb(3, 4, 6));
            canvas.drawOval(screen.left + deviceWidth * 0.10f, screen.top + dp(8),
                    screen.left + deviceWidth * 0.19f, screen.top + dp(17), paint);

            textPaint.setColor(Color.WHITE);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
            textPaint.setTextSize(deviceWidth * 0.205f);
            String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
            canvas.drawText(time, device.centerX(), screen.top + deviceHeight * 0.34f, textPaint);

            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            textPaint.setTextSize(deviceWidth * 0.047f);
            String date = new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(new Date());
            canvas.drawText(date, device.centerX(), screen.top + deviceHeight * 0.385f, textPaint);

            textPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            textPaint.setTextSize(deviceWidth * 0.037f);
            textPaint.setAlpha(225);
            canvas.drawText("Swipe up to unlock", device.centerX(), screen.bottom - deviceHeight * 0.075f, textPaint);
            textPaint.setAlpha(255);

            paint.setColor(Color.argb(210, 255, 255, 255));
            canvas.drawRoundRect(device.centerX() - deviceWidth * 0.12f,
                    screen.bottom - dp(11), device.centerX() + deviceWidth * 0.12f,
                    screen.bottom - dp(7), dp(4), dp(4), paint);
            canvas.restoreToCount(save);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));
            paint.setColor(Color.rgb(91, 98, 113));
            canvas.drawRoundRect(device, radius, radius, paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }
}
