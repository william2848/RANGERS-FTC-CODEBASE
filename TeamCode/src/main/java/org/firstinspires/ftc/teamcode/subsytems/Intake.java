package org.firstinspires.ftc.teamcode.subsytems;

import static com.seattlesolvers.solverslib.hardware.motors.Motor.ZeroPowerBehavior.FLOAT;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.motors.Motor;

public class Intake extends SubsystemBase {

    private final Motor intake;
    private double power = 0;

    public Intake(HardwareMap hardwareMap) {
        intake = new Motor(hardwareMap, "intake");
        intake.setRunMode(Motor.RunMode.RawPower);
        intake.setZeroPowerBehavior(FLOAT);
        register();
    }

    public void setIntakeOnly(double power) {
        this.power = -power;
    }

    public void stop() {
        setIntakeOnly(0);
    }

    public void outtaker(){
        setIntakeOnly(-1);
    }


    public Command outtake() {
        return new InstantCommand(() -> setIntakeOnly(-1), this);
    }

    public Command runIntake(double intakePower) {
        return new InstantCommand(() -> setIntakeOnly(intakePower), this);
    }

    public Command stopIntake() {
        return new InstantCommand(this::stop, this);
    }
    public double getIntakePower(){
        return this.power;
    }

    @Override
    public void periodic(){
        intake.set(power);
    }
}