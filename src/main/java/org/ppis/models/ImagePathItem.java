package org.ppis.models;

import java.nio.file.Path;

public class ImagePathItem {
    private Path imagePath;
    private String name;

    public ImagePathItem(Path imagePath, String name) {
        this.imagePath = imagePath;
        this.name = name;
    }

    public Path getImagePath() { return imagePath; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return name; // This is what ComboBox displays
    }
    
}
