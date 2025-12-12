package com.collector.domain;

import java.util.List;

public interface CommentFetcher {
    List<Comment> fetchComments(CollectRequest request);
}