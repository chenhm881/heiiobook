package com.chm.book.article.domain;

import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Data
public class Article {
    private Integer id;

    private Integer commentCounts;

    private Date createDate;

    private String summary;

    private String title;

    private Integer viewCounts;

    private Integer likeCounts;

    private Integer weight;

    private Integer status;

    private Long authorId;

    private String content;

    private String contentHtml;

    private CategoryEntity category;

    private List<TagEntity>  tags;

    @Override
    public String toString() {
        return "Article{" +
                "id=" + id +
                ", commentCounts=" + commentCounts +
                ", createDate=" + createDate +
                ", summary='" + summary + '\'' +
                ", title='" + title + '\'' +
                ", viewCounts=" + viewCounts +
                ", likeCounts=" + likeCounts +
                ", weight=" + weight +
                ", status=" + status +
                ", authorId=" + authorId +
                ", content='" + content + '\'' +
                ", contentHtml='" + contentHtml + '\'' +
                ", category=" + category +
                ", tags=" + tags +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Article article = (Article) o;
        return Objects.equals(id, article.id) && Objects.equals(commentCounts, article.commentCounts) && Objects.equals(createDate, article.createDate) && Objects.equals(summary, article.summary) && Objects.equals(title, article.title) && Objects.equals(viewCounts, article.viewCounts) && Objects.equals(likeCounts, article.likeCounts) && Objects.equals(weight, article.weight) && Objects.equals(status, article.status) && Objects.equals(authorId, article.authorId) && Objects.equals(content, article.content) && Objects.equals(contentHtml, article.contentHtml) && Objects.equals(category, article.category) && Objects.equals(tags, article.tags);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, commentCounts, createDate, summary, title, viewCounts, likeCounts, weight, status, authorId, content, contentHtml, category, tags);
    }
}
