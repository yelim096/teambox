package com.notice;

public class NoticeDTO {

    private int nid;
    private String title;
    private String content;
    private String admin;
    private String createday;
    private String important;

    public NoticeDTO() {
    }

    public NoticeDTO(String title, String content, String admin, String important) {
        this.title = title;
        this.content = content;
        this.admin = admin;
        this.important = important;
    }

    public int getNid() {
        return nid;
    }

    public void setNid(int nid) {
        this.nid = nid;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAdmin() {
        return admin;
    }

    public void setAdmin(String admin) {
        this.admin = admin;
    }

    public String getCreateday() {
        return createday;
    }

    public void setCreateday(String createday) {
        this.createday = createday;
    }

    public String getImportant() {
        return important;
    }

    public void setImportant(String important) {
        this.important = important;
    }
}