package org.firstinspires.ftc.teamcode.subsytems;

import static com.seattlesolvers.solverslib.hardware.motors.Motor.ZeroPowerBehavior.FLOAT;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;
//import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
import com.seattlesolvers.solverslib.hardware.motors.MotorGroup;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.tuning.FlywheelPIDF;

public class Shooter extends SubsystemBase {

    private enum Mode { OFF, VELOCITY, MAX, REVERSE }

    private final MotorEx rightShooter;
    private final MotorEx shooterExtra;
    private final MotorEx leftShooter;
    private final MotorGroup shooterMotors;

    private final FlywheelPIDF pid = new FlywheelPIDF();
    private final VoltageSensor voltageSensor;
    private final ElapsedTime loopTimer = new ElapsedTime();
    private final ElapsedTime voltageTimer = new ElapsedTime();
    private double batteryVolts = 12.0;

    private Mode mode = Mode.OFF;
    private double targetRPM;
    private Telemetry telemetry;
    private boolean isOn = false;

    public Shooter(HardwareMap hardwareMap, Telemetry shooterTelemetry){
        this(hardwareMap);
        telemetry = shooterTelemetry;
    }

    public Shooter(HardwareMap hardwareMap){
        shooterExtra = new MotorEx(hardwareMap,"shooterExtra",RobotConstants.shooterConstants.TICKS_PER_SEC, RobotConstants.shooterConstants.MAX_RPM);
        rightShooter = new MotorEx(hardwareMap, "rightShooter", RobotConstants.shooterConstants.TICKS_PER_SEC, RobotConstants.shooterConstants.MAX_RPM);
        leftShooter = new MotorEx(hardwareMap, "leftShooter", RobotConstants.shooterConstants.TICKS_PER_SEC, RobotConstants.shooterConstants.MAX_RPM);
        rightShooter.setInverted(true);
        shooterExtra.setInverted(true);
        shooterMotors = new MotorGroup(leftShooter, shooterExtra, rightShooter);
        for (MotorEx m : new MotorEx[]{leftShooter, rightShooter, shooterExtra}) {
            m.setRunMode(Motor.RunMode.RawPower);
            m.setZeroPowerBehavior(FLOAT);
        }
        voltageSensor = hardwareMap.voltageSensor.iterator().next();
        batteryVolts = voltageSensor.getVoltage();
        updateCoefficiants();
        register();
    }

    public void updateCoefficiants(){
        pid.kP = RobotConstants.shooterConstants.kP;
        pid.kI = RobotConstants.shooterConstants.kI;
        pid.kD = RobotConstants.shooterConstants.kD;
        pid.kS = RobotConstants.shooterConstants.kS;
        pid.kV = RobotConstants.shooterConstants.kV;
    }
    public void shootMax(){
        mode = Mode.MAX;
    }
    public void stopIdle(boolean stop){
        this.isOn = stop;
    }
    public void idle(){setPower(RobotConstants.shooterConstants.IDLE_POWER);}
    public void shoot(double targetRPM){
        if(targetRPM==0)
            this.targetRPM = RobotConstants.shooterConstants.TWO_SHOT_RPM;
        else
            this.targetRPM = targetRPM;
        mode = Mode.VELOCITY;
    }
    public double getTargetRPM(){return this.targetRPM;}
    public Command stopCommand(){return new InstantCommand(this::stop);}
    public void stop(){
        mode = Mode.OFF;
    }
    public void stopWithoutIdle(){
        mode = Mode.OFF;
        isOn = true;
    }
    public void unJammer(){
        mode = Mode.REVERSE;
    }

    public void end(){stop();}
    public double getVelocity(){return shooterMotors.getVelocity();}
    public double getLeftRPM(){ return Math.abs(leftShooter.getCorrectedVelocity()) * 60.0 / RobotConstants.shooterConstants.TICKS_PER_SEC; }
    public double getRightRPM(){ return Math.abs(rightShooter.getCorrectedVelocity()) * 60.0 / RobotConstants.shooterConstants.TICKS_PER_SEC; }
    public double getRPM(){ return (getLeftRPM() + getRightRPM()) / 2.0; }
    public double getBatteryVolts(){ return batteryVolts; }


    public boolean isAtSpeed(){
        return this.targetRPM > 0 && getLeftRPM() >= this.targetRPM * .98;
    }

    private void setPower(double power){
        leftShooter.set(power);
        rightShooter.set(power);
        shooterExtra.set(power);
    }


    @Override
    public void periodic(){
        double dt = loopTimer.seconds();
        loopTimer.reset();
        if (voltageTimer.seconds() > 0.1) {
            batteryVolts = voltageSensor.getVoltage();
            voltageTimer.reset();
        }
        updateCoefficiants();

        if (isOn || mode == Mode.OFF) {
            pid.reset();
            if (isOn) setPower(0);
            else this.idle();
        } else if (mode == Mode.VELOCITY) {
            setPower(pid.calculate(targetRPM, getRPM(), batteryVolts, dt));
        } else if (mode == Mode.MAX) {
            pid.reset();
            setPower(1);
        } else {
            pid.reset();
            double volts = RobotConstants.shooterConstants.kS + RobotConstants.shooterConstants.kV * targetRPM;
            setPower(-Math.min(1, volts / Math.max(batteryVolts, 7.0)));
        }

        if (telemetry != null) telemetry.addData("Shooter Velocity", this.getVelocity());


    }
}
