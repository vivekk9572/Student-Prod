package models;

public class StudySession {
    private int id;
    private int studentId;
    private String subject;
    private double hoursStudied;
    private int score;
    private String sessionDate;

    public StudySession() {}

    public int getId()                  { return id; }
    public void setId(int id)           { this.id = id; }

    public int getStudentId()                 { return studentId; }
    public void setStudentId(int sid)         { this.studentId = sid; }

    public String getSubject()              { return subject; }
    public void setSubject(String s)        { this.subject = s; }

    public double getHoursStudied()             { return hoursStudied; }
    public void setHoursStudied(double h)       { this.hoursStudied = h; }

    public int getScore()               { return score; }
    public void setScore(int score)     { this.score = score; }

    public String getSessionDate()          { return sessionDate; }
    public void setSessionDate(String d)    { this.sessionDate = d; }
}
