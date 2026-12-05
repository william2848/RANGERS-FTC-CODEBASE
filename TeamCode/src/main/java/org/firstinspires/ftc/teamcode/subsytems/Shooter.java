package org.firstinspires.ftc.teamcode.subsytems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.Commands;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
import com.seattlesolvers.solverslib.hardware.motors.MotorGroup;
import com.seattlesolvers.solverslib.hardware.servos.ServoEx;

import lombok.Setter;

public class Shooter extends SubsystemBase {

    private DcMotorEx flyWheel;
    private DcMotorEx topRoller;
    private MotorGroup shooters;
    private ServoEx hold;
    private boolean isOpen = false;
    private double setVelocity = 0;      // one target for both wheels
    private double targetDist = 3.33;


    @Setter private boolean tYAdjust = false;
    private double kY = .85;

    @Setter private double tY = 0;



    public Shooter(HardwareMap hardwareMap){
        flyWheel = hardwareMap.get(DcMotorEx.class, "flyWheel");
        topRoller = hardwareMap.get(DcMotorEx.class, "topRoller");
        hold = new ServoEx(hardwareMap, "hold");
        flyWheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        topRoller.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flyWheel.setVelocityPIDFCoefficients(35,5,0,0);
        topRoller.setVelocityPIDFCoefficients(35,5,0,0);
        flyWheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        topRoller.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);


        close();
        register();

    }
    private void open()  { hold.set(0.5); isOpen = true; }
    private void close() { hold.set(0.1); isOpen = false; }
    public void setTargetDist(double dist) { targetDist = dist; }


    public boolean getIsOpen() { return isOpen; }
    private void stop() {
        flyWheel.setVelocity(0);
        topRoller.setVelocity(0);
    }
    private void startShoot() {
        // Tell the hive the target speed (ticks/sec). The hub's PIDF does the rest.
        flyWheel.setVelocity(setVelocity);
        topRoller.setVelocity(setVelocity +(tYAdjust ? (tY * kY+40) : 0));
    }
    public boolean readyToShoot() {
        return Math.abs(topRoller.getVelocity() - setVelocity) < 30
                && Math.abs(flyWheel.getVelocity() - setVelocity) < 30
                && flyWheel.getVelocity() > 0;
    }
    public double getTargetVelocity()    { return setVelocity; }
    public double getFlywheelVelocity()  { return flyWheel.getVelocity(); }
    public double getTopRollerVelocity() { return topRoller.getVelocity(); }
    @Override
    public void periodic() {
        setVelocity = targetDist * 250;
    }
    public Command shoot() {
        return Commands.startRun(
                this::startShoot,          // on start: spin up
                () -> {                    // every loop after:
                    startShoot();          // re-send target so distance changes take effect
                    if (readyToShoot()) open(); else close();   // gate opens only at speed
                },
                this);
    }
    public Command idle() {
        return Commands.runOnce(() -> {
            stop();     // wheels to 0
            close();    // gate shut
        }, this);
    }
}
