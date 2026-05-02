package models;

public class Todo {
    private int id;
    private int studentId;
    private String task;
    private String subject;
    private String dueDate;
    private boolean isDone;

    public Todo() {}

    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public int getStudentId()                   { return studentId; }
    public void setStudentId(int sid)           { this.studentId = sid; }

    public String getTask()               { return task; }
    public void setTask(String task)      { this.task = task; }

    public String getSubject()                { return subject; }
    public void setSubject(String s)          { this.subject = s; }

    public String getDueDate()                { return dueDate; }
    public void setDueDate(String d)          { this.dueDate = d; }

    public boolean isDone()               { return isDone; }
    public void setDone(boolean done)     { this.isDone = done; }
}
