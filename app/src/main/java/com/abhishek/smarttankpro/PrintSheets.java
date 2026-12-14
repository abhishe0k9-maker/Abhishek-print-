package com.abhishek.smarttankpro;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Holds rendered print sheets as compressed JPEG bytes instead of full bitmaps.
 * A 300 DPI A4 bitmap needs about 35 MB of RAM, so keeping 20+ of them used to crash the app on long PDFs.
 * Also writes a compact PDF straight from those JPEGs (no PdfDocument, so memory stays low).
 */
final class PrintSheets {
    private final List<byte[]> jpegs = new ArrayList<>();
    private final List<int[]> dims = new ArrayList<>();

    int size() { return jpegs.size(); }

    /** Compress a freshly drawn sheet and release its bitmap memory. */
    void add(Bitmap sheet) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(512 * 1024);
        sheet.compress(Bitmap.CompressFormat.JPEG, 96, out);
        jpegs.add(out.toByteArray());
        dims.add(new int[]{sheet.getWidth(), sheet.getHeight()});
        sheet.recycle();
    }

    /** Re-use the same sheet again (copies) without storing it twice. */
    void addFrom(PrintSheets other, int index) {
        jpegs.add(other.jpegs.get(index));
        dims.add(other.dims.get(index));
    }

    /** Decode one sheet on demand. Caller may recycle it after use. */
    Bitmap get(int index) {
        byte[] d = jpegs.get(index);
        return BitmapFactory.decodeByteArray(d, 0, d.length);
    }

    byte[] firstJpeg() { return jpegs.get(0); }

    byte[] toPdf(int ptW, int ptH) throws IOException {
        List<int[]> d = new ArrayList<>(dims);
        return buildPdf(new ArrayList<>(jpegs), d, ptW, ptH);
    }

    /** Pure-Java PDF writer: one full-page JPEG image per page. */
    static byte[] buildPdf(List<byte[]> jpegs, List<int[]> dims, int ptW, int ptH) throws IOException {
        int n = jpegs.size();
        ByteArrayOutputStream out = new ByteArrayOutputStream(1024 + n * 1024);
        long[] offsets = new long[2 + n * 3 + 1];
        write(out, "%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n");

        offsets[1] = out.size();
        write(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < n; i++) kids.append(3 + i * 3).append(" 0 R ");
        offsets[2] = out.size();
        write(out, "2 0 obj\n<< /Type /Pages /Kids [ " + kids + "] /Count " + n + " >>\nendobj\n");

        for (int i = 0; i < n; i++) {
            int pageObj = 3 + i * 3, contentObj = pageObj + 1, imageObj = pageObj + 2;
            byte[] jpg = jpegs.get(i);
            int w = dims.get(i)[0], h = dims.get(i)[1];

            offsets[pageObj] = out.size();
            write(out, pageObj + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + ptW + " " + ptH + "] "
                    + "/Resources << /XObject << /Im0 " + imageObj + " 0 R >> >> /Contents " + contentObj + " 0 R >>\nendobj\n");

            String content = "q\n" + ptW + " 0 0 " + ptH + " 0 0 cm\n/Im0 Do\nQ\n";
            offsets[contentObj] = out.size();
            write(out, contentObj + " 0 obj\n<< /Length " + content.length() + " >>\nstream\n" + content + "endstream\nendobj\n");

            offsets[imageObj] = out.size();
            write(out, imageObj + " 0 obj\n<< /Type /XObject /Subtype /Image /Width " + w + " /Height " + h
                    + " /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length " + jpg.length + " >>\nstream\n");
            out.write(jpg);
            write(out, "\nendstream\nendobj\n");
        }

        int objCount = 3 + n * 3;
        long xrefPos = out.size();
        StringBuilder x = new StringBuilder();
        x.append("xref\n0 ").append(objCount).append("\n");
        x.append("0000000000 65535 f \n");
        for (int i = 1; i < objCount; i++) x.append(String.format(java.util.Locale.US, "%010d 00000 n \n", offsets[i]));
        x.append("trailer\n<< /Size ").append(objCount).append(" /Root 1 0 R >>\nstartxref\n").append(xrefPos).append("\n%%EOF\n");
        write(out, x.toString());
        return out.toByteArray();
    }

    private static void write(ByteArrayOutputStream out, String s) throws IOException {
        out.write(s.getBytes(StandardCharsets.ISO_8859_1));
    }
}
