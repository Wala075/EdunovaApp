package Edunova.Utils.Cours;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;

import java.awt.image.BufferedImage;

public class QRCodeUtil {
    private QRCodeUtil() {}

    /** Génère un QR encodant le contenu donné. */
    public static BufferedImage generate(String content, int size) throws Exception {
        BitMatrix matrix = new MultiFormatWriter()
                .encode(content, BarcodeFormat.QR_CODE, size, size);
        return MatrixToImageWriter.toBufferedImage(matrix);
    }

    /** Version pratique : retourne directement une Image utilisable dans un ImageView. */
    public static Image generateFxImage(String content, int size) throws Exception {
        BufferedImage img = generate(content, size);
        return SwingFXUtils.toFXImage(img, null);
    }
}
