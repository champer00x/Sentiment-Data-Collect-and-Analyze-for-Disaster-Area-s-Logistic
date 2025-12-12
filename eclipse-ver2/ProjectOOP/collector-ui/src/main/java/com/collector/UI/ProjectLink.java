
// package project;
package com.collector.UI;

public class ProjectLink {
    private final String name;
    private final String url;

    public ProjectLink(String name, String url) {
        this.name = name;
        this.url = url;
    }

    public String getName() { return name; }
    public String getUrl() { return url; }

    @Override
    public String toString() {
        return name; 
    }
}
