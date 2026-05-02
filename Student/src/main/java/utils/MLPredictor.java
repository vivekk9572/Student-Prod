package utils;

import java.util.List;

// Simple Linear Regression - ML component
// Predicts score based on hours studied
// Formula: score = m * hours + b
public class MLPredictor {

    private double slope;      // m
    private double intercept;  // b
    private boolean trained = false;

    // Train model using past study sessions data
    public void train(List<Double> hours, List<Integer> scores) {
        int n = hours.size();
        if (n < 2) {
            // Not enough data, use default values
            slope = 10.0;
            intercept = 40.0;
            trained = true;
            return;
        }

        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;

        for (int i = 0; i < n; i++) {
            double x = hours.get(i);
            double y = scores.get(i);
            sumX  += x;
            sumY  += y;
            sumXY += x * y;
            sumX2 += x * x;
        }

        double denominator = (n * sumX2) - (sumX * sumX);
        if (denominator == 0) {
            slope = 0;
            intercept = sumY / n;
        } else {
            slope     = ((n * sumXY) - (sumX * sumY)) / denominator;
            intercept = (sumY - slope * sumX) / n;
        }

        trained = true;
        System.out.println("Model trained - slope: " + slope + ", intercept: " + intercept);
    }

    // Predict score for given hours
    public double predict(double hoursToStudy) {
        if (!trained) {
            return 70.0; // default if model not trained
        }
        double predicted = slope * hoursToStudy + intercept;
        // score 0-100 ke beech rakhna
        predicted = Math.max(0, Math.min(100, predicted));
        return Math.round(predicted * 10.0) / 10.0;
    }

    // R-squared value - model accuracy
    public double getRSquared(List<Double> hours, List<Integer> scores) {
        if (!trained || hours.size() < 2) return 0;

        double meanY = scores.stream().mapToInt(i -> i).average().orElse(0);
        double ssTot = 0, ssRes = 0;

        for (int i = 0; i < hours.size(); i++) {
            double actual    = scores.get(i);
            double predicted = predict(hours.get(i));
            ssTot += Math.pow(actual - meanY, 2);
            ssRes += Math.pow(actual - predicted, 2);
        }

        if (ssTot == 0) return 1.0;
        double r2 = 1 - (ssRes / ssTot);
        return Math.round(r2 * 100.0) / 100.0;
    }

    public double getSlope()     { return slope; }
    public double getIntercept() { return intercept; }
    public boolean isTrained()   { return trained; }
}
