package DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PageResponse<T> {
    private List<T> content;
    private PageMetaDTO meta;

    public List<T> getContent() {
        return content;
    }

    public void setContent(List<T> content) {
        this.content = content;
    }

    public PageMetaDTO getMeta() {
        return meta;
    }

    public void setMeta(PageMetaDTO meta) {
        this.meta = meta;
    }
}
