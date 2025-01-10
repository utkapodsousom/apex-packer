package org.astrum;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class Packer {
    public static void zipDirectory(String sourceDirPath, String zipFilePath) {
        Path sourceDir = Paths.get(sourceDirPath);
        try (ZipOutputStream stream = new ZipOutputStream(new FileOutputStream(zipFilePath))) {
            zipDirectory(sourceDir.toFile(), sourceDir.getFileName().toString(), stream);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void zipDirectory(File folder, String baseFolderName, ZipOutputStream stream) {
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    zipDirectory(file, baseFolderName + "/" + file.getName(), stream); 
                } else {
                    try (FileInputStream fileInputStream = new FileInputStream(file)) {
                        ZipEntry zipEntry = new ZipEntry(baseFolderName + "/" + file.getName());
                        stream.putNextEntry(zipEntry);
                        byte[] buffer = new byte[1024];
                        int length;
                        while ((length = fileInputStream.read(buffer)) >= 0) {
                            stream.write(buffer, 0, length);
                        }
                        stream.closeEntry();
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }
                }
            }
        }
    }

    public static void zipMultipleDirectories(String workingDirPath) {
        File workingDir = new File(workingDirPath);
        File[] folders = workingDir.listFiles(File::isDirectory);

        if (folders != null) {
            for (File folder : folders) {
                String zipFilePath = workingDirPath + File.separator + folder.getName() + ".zip"; 
                zipDirectory(folder.getAbsolutePath(), zipFilePath);
                System.out.println("Zipped: " + folder.getName() + " to " + zipFilePath);
            }
        } else {
            System.out.println("No folders found in specified directory");
        }
    } 
}
