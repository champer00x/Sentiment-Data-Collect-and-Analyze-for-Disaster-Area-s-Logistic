
package com.collector.domain;

import java.time.Instant;

public class Comment {

    private String id;
    private String author;
    private String text;
    private Instant createdAt;
    private String source; // YOUTUBE / REDDIT / ...

    public Comment() {
    }

    public Comment(String id, String author, String text, Instant createdAt, String source) {
        this.id = id;
        this.author = author;
        this.text = text;
        this.createdAt = createdAt;
        this.source = source;
    }

    public String getId() {
        return id;
    }

    public String getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getSource() {
        return source;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
