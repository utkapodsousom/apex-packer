package org.astrum;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Base64;

public class Encoder {
    public static String encode(String url) throws IOException {
        File file = new File(url);
        byte[] fileContent = new byte[(int) file.length()];
        
        try (FileInputStream fis = new FileInputStream(file)) {
            fis.read(fileContent);
        }

        return Base64.getUrlEncoder().encodeToString(fileContent);
    }
}
