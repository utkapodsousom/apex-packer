package org.astrum;

import java.io.File;

public class Folder extends File {
    private int version;

    public Folder(String pathname) {
        super(pathname);
        this.version = 1;
    }

    public int getVersion() {
        return version;
    }

    public void incrementVersion() {
        int currentVersion = getVersion();
        this.version = currentVersion + 1;
    }

    public String getFolderName() {
        return this.getName().trim();
    }
}
