package app.service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;

@Service
public class CloudinaryService {

    private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;

    private final Cloudinary cloudinary;

    public CloudinaryService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    public String uploadAvatar(MultipartFile image) throws IOException {
        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Please choose an image to upload.");
        }
        if (image.getSize() > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException("The image must be 5 MB or smaller.");
        }

        String contentType = image.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed.");
        }

        Map<String, Object> options = new HashMap<>();
        options.put("folder", "bt6/avatars");
        options.put("transformation", "c_fill,w_400,h_400,g_face");

        Map<?, ?> result = cloudinary.uploader().upload(image.getBytes(), options);
        Object secureUrl = result.get("secure_url");
        if (secureUrl == null) {
            throw new IOException("Cloudinary did not return a secure URL.");
        }
        return secureUrl.toString();
    }
}
