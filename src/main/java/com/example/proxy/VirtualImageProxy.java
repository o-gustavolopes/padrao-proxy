package com.example.proxy;

import java.util.Objects;

public class VirtualImageProxy implements Image {

    private final String path;
    private final int sizeBytes;
    private RealImage real;
    private String cachedRender;
    private int loadCount;

    public VirtualImageProxy(String path, int sizeBytes) {
        this.path = Objects.requireNonNull(path);
        this.sizeBytes = sizeBytes;
    }

    @Override
    public String render() {
        if (real == null) {
            real = new RealImage(path, sizeBytes);
            loadCount++;
        }
        if (cachedRender == null) {
            cachedRender = real.render();
        }
        return cachedRender;
    }

    @Override
    public String getPath() { return path; }

    @Override
    public int getSizeBytes() { return sizeBytes; }

    public int loadCount() { return loadCount; }

    public boolean isLoaded() { return real != null; }
}
