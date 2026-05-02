package servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import dao.StudySessionDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import utils.MLPredictor;

@WebServlet("/predict")
public class PredictServlet extends HttpServlet {

    private StudySessionDAO sessionDAO = new StudySessionDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("studentId") == null) {
            out.print("{\"error\": \"Login required\"}");
            return;
        }

        int studentId = (int) session.getAttribute("studentId");
        String hoursParam = req.getParameter("hours");

        double hoursInput = 3.0; // default
        try {
            if (hoursParam != null && !hoursParam.trim().isEmpty()) {
                hoursInput = Double.parseDouble(hoursParam.trim());
            }
        } catch (NumberFormatException e) {
            // use default 3.0
        }

        // FIX: Ab Map<String, List<Number>> aa raha hai - no ClassCastException
        Map<String, List<Number>> data = sessionDAO.getHoursAndScores(studentId);
        List<Number> hoursObj  = data.get("hours");
        List<Number> scoresObj = data.get("scores");

        List<Double>  hoursList  = new ArrayList<>();
        List<Integer> scoresList = new ArrayList<>();

        for (Number n : hoursObj)  hoursList.add(n.doubleValue());
        for (Number n : scoresObj) scoresList.add(n.intValue());

        // Train ML model
        MLPredictor model = new MLPredictor();
        model.train(hoursList, scoresList);

        double predictedScore = model.predict(hoursInput);
        double r2             = model.getRSquared(hoursList, scoresList);

        String suggestion;
        if (predictedScore >= 85) {
            suggestion = "Excellent! Keep up this study routine.";
        } else if (predictedScore >= 70) {
            suggestion = "Good progress. Try adding 1 more hour daily.";
        } else if (predictedScore >= 55) {
            suggestion = "Average. Focus on weak subjects and revise notes.";
        } else {
            suggestion = "Needs improvement. Study consistently and solve past papers.";
        }

        out.print("{" +
            "\"predictedScore\": " + predictedScore + "," +
            "\"hoursInput\": "     + hoursInput      + "," +
            "\"r2\": "             + r2               + "," +
            "\"datapointsUsed\": " + hoursList.size() + "," +
            "\"suggestion\": \""   + suggestion       + "\"" +
        "}");
    }

    // GET - add new study session
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("studentId") == null) {
            out.print("{\"error\": \"Login required\"}");
            return;
        }

        int studentId = (int) session.getAttribute("studentId");
        String subject    = req.getParameter("subject");
        String hoursParam = req.getParameter("hours");
        String scoreParam = req.getParameter("score");
        String date       = req.getParameter("date");

        // FIX: Null parameter check karo pehle
        if (subject == null || hoursParam == null || scoreParam == null || date == null) {
            out.print("{\"success\": false, \"error\": \"Missing parameters\"}");
            return;
        }

        try {
            double h = Double.parseDouble(hoursParam.trim());
            int s    = Integer.parseInt(scoreParam.trim());

            // FIX: Score 0-100 ke beech hona chahiye
            if (s < 0 || s > 100) {
                out.print("{\"success\": false, \"error\": \"Score must be between 0 and 100\"}");
                return;
            }
            // FIX: Hours negative nahi honi chahiye
            if (h < 0) {
                out.print("{\"success\": false, \"error\": \"Hours cannot be negative\"}");
                return;
            }

            boolean ok = sessionDAO.addSession(studentId, subject.trim(), h, s, date.trim());
            out.print("{\"success\": " + ok + "}");
        } catch (NumberFormatException e) {
            out.print("{\"success\": false, \"error\": \"Invalid number format\"}");
        }
    }
}