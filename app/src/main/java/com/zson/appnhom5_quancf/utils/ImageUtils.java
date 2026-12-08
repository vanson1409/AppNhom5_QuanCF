package com.zson.appnhom5_quancf.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.LruCache;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class ImageUtils {

    private static LruCache<String, Bitmap> memoryCache;

    static {
        int maxMemory = (int) (Runtime.getRuntime().maxMemory() / 1024);
        int cacheSize = maxMemory / 8; // 1/8th of available memory in KB
        memoryCache = new LruCache<String, Bitmap>(cacheSize) {
            @Override
            protected int sizeOf(String key, Bitmap bitmap) {
                return bitmap.getByteCount() / 1024;
            }
        };
    }

    private static void addBitmapToMemoryCache(String key, Bitmap bitmap) {
        if (key != null && bitmap != null && getBitmapFromMemCache(key) == null) {
            memoryCache.put(key, bitmap);
        }
    }

    private static Bitmap getBitmapFromMemCache(String key) {
        return key != null ? memoryCache.get(key) : null;
    }

    public static String saveUriToInternalStorage(Context context, Uri sourceUri) {
        if (sourceUri == null) return "";
        try {
            // First decode bounds to check dimensions
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            InputStream inputBounds = context.getContentResolver().openInputStream(sourceUri);
            BitmapFactory.decodeStream(inputBounds, null, options);
            if (inputBounds != null) inputBounds.close();

            int reqWidth = 600;
            int reqHeight = 600;
            options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
            options.inJustDecodeBounds = false;

            InputStream inputActual = context.getContentResolver().openInputStream(sourceUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputActual, null, options);
            if (inputActual != null) inputActual.close();

            if (bitmap == null) return "";

            File dir = new File(context.getFilesDir(), "product_images");
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File file = new File(dir, "prod_" + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream fos = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos);
                fos.flush();
            }

            addBitmapToMemoryCache(file.getAbsolutePath(), bitmap);
            return file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    private static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    public static void bindProductImage(Context context, String imageResName, String category, ImageView imgProduct, TextView tvFallbackEmoji) {
        if (imageResName != null && !imageResName.trim().isEmpty()) {
            String trimmedPath = imageResName.trim();

            // Case 1: Check if it's a valid local file path
            File file = new File(trimmedPath);
            if (file.exists()) {
                Bitmap cachedBitmap = getBitmapFromMemCache(trimmedPath);
                if (cachedBitmap != null) {
                    imgProduct.setImageBitmap(cachedBitmap);
                    imgProduct.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    imgProduct.setVisibility(View.VISIBLE);
                    if (tvFallbackEmoji != null) tvFallbackEmoji.setVisibility(View.GONE);
                    return;
                } else {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inSampleSize = 2; // scale down slightly for fast loading
                    Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(), options);
                    if (bitmap != null) {
                        addBitmapToMemoryCache(trimmedPath, bitmap);
                        imgProduct.setImageBitmap(bitmap);
                        imgProduct.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        imgProduct.setVisibility(View.VISIBLE);
                        if (tvFallbackEmoji != null) tvFallbackEmoji.setVisibility(View.GONE);
                        return;
                    }
                }
            }

            // Case 2: Check if it's a drawable resource name in res/drawable
            int resId = context.getResources().getIdentifier(trimmedPath, "drawable", context.getPackageName());
            if (resId != 0) {
                imgProduct.setImageResource(resId);
                imgProduct.setScaleType(ImageView.ScaleType.CENTER_CROP);
                imgProduct.setVisibility(View.VISIBLE);
                if (tvFallbackEmoji != null) tvFallbackEmoji.setVisibility(View.GONE);
                return;
            }
        }

        // Case 3: Fallback to Category Emoji
        imgProduct.setVisibility(View.GONE);
        if (tvFallbackEmoji != null) {
            tvFallbackEmoji.setVisibility(View.VISIBLE);
            tvFallbackEmoji.setText(getEmojiByCategory(category));
        }
    }

    public static String getEmojiByCategory(String category) {
        if (category == null) return "☕";
        switch (category.trim()) {
            case "Trà trái cây":
                return "🍹";
            case "Trà sữa":
                return "🧋";
            case "Đá xay":
                return "🍵";
            case "Cà phê":
            default:
                return "☕";
        }
    }
}
