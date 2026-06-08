package com.example.proxy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class LoggingImageProxy implements Image {

    private final Image delegate;
    private final List<String> log = new ArrayList<>();

    public LoggingImageProxy(Image delegate) {
        this.delegate = Objects.requireNonNull(delegate);
    }

    @Override
    public String render() {
        log.add("render " + delegate.getPath());
        return delegate.render();
    }

    @Override
    public String getPath() {
        log.add("getPath");
        return delegate.getPath();
    }

    @Override
    public int getSizeBytes() {
        log.add("getSizeBytes");
        return delegate.getSizeBytes();
    }

    public List<String> getLog() {
        return Collections.unmodifiableList(new ArrayList<>(log));
    }
}
