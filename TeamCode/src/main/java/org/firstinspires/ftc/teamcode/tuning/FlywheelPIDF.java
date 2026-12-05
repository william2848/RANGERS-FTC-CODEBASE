package org.firstinspires.ftc.teamcode.tuning;

public class FlywheelPIDF {
    public double kP, kI, kD, kS, kV;
    public double iZone = 150;
    public double iMaxVolts = 2.0;

    private double integral;
    private double lastMeasured;
    private boolean hasLast;
    private double lastVolts;

    public double calculate(double targetRpm, double measuredRpm, double batteryVolts, double dt) {
        if (targetRpm <= 0) {
            reset();
            return 0;
        }
        double error = targetRpm - measuredRpm;

        if (dt > 0 && Math.abs(error) < iZone) integral += error * dt;
        if (kI > 0) {
            double lim = iMaxVolts / kI;
            integral = clamp(integral, -lim, lim);
        } else {
            integral = 0;
        }

        double deriv = (hasLast && dt > 0) ? -(measuredRpm - lastMeasured) / dt : 0;
        lastMeasured = measuredRpm;
        hasLast = true;

        lastVolts = kS + kV * targetRpm + kP * error + kI * integral + kD * deriv;
        return clamp(lastVolts / Math.max(batteryVolts, 7.0), 0, 1);
    }

    public void reset() {
        integral = 0;
        hasLast = false;
        lastVolts = 0;
    }

    public double getLastVolts() { return lastVolts; }

    static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }
}
