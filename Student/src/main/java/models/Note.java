package models;

public class Note {
    private int id;
    private int studentId;
    private String title;
    private String content;
    private String subject;
    private String createdAt;

    public Note() {}

    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public int getStudentId()                   { return studentId; }
    public void setStudentId(int studentId)     { this.studentId = studentId; }

    public String getTitle()              { return title; }
    public void setTitle(String title)    { this.title = title; }

    public String getContent()                { return content; }
    public void setContent(String content)    { this.content = content; }

    public String getSubject()                { return subject; }
    public void setSubject(String subject)    { this.subject = subject; }

    public String getCreatedAt()              { return createdAt; }
    public void setCreatedAt(String c)        { this.createdAt = c; }
}
