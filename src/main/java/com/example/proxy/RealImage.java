package com.example.proxy;

import java.util.concurrent.atomic.AtomicInteger;

public class RealImage implements Image {

    private static final AtomicInteger instances = new AtomicInteger();

    public static int instancesCreated() { return instances.get(); }
    public static void resetCounter()    { instances.set(0); }

    private final String path;
    private final int sizeBytes;

    public RealImage(String path, int sizeBytes) {
        this.path = path;
        this.sizeBytes = sizeBytes;
        instances.incrementAndGet();
        loadFromDisk();
    }

    private void loadFromDisk() {
    }

    @Override
    public String render() {
        return "[render " + path + " (" + sizeBytes + " bytes)]";
    }

    @Override
    public String getPath()      { return path; }

    @Override
    public int getSizeBytes()    { return sizeBytes; }
}
