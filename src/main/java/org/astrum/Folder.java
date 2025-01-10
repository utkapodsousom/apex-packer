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

    public void setVersion() {
        this.version = version + 1;
    }
}
