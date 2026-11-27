package com.logandhillon.logangamelib.resource;

/**
 * A font resource that resolves to its family name without checked I/O failures.
 */
public interface FontResource extends IResource<String> {
    @Override
    String load();
}
