package org.firstinspires.ftc.teamcode.subsytems;

import static com.seattlesolvers.solverslib.hardware.motors.Motor.ZeroPowerBehavior.FLOAT;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.Commands;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.HardwareDevice;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

public class Intake extends SubsystemBase {


    private MotorEx intake;
    private double power = 0;


    public Intake(HardwareMap hardwareMap){
        intake = new MotorEx(hardwareMap, "transition");
        intake.setRunMode(MotorEx.RunMode.RawPower);
        intake.setZeroPowerBehavior(FLOAT);
        intake.setInverted(true);
        register();
    }

    public void setIntake(double power){
        this.power = power;
    }
    public void stop(){
        setIntake(0);
    }
    public void outtake(){
        setIntake(-1);
    }
    public Command runIntake(){
        return Commands.runOnce(()-> setIntake(1),this);
    }

    public Command stopIntake(){
        return Commands.runOnce(()-> stop(),this);
    }

    public Command reverseIntake(){
        return Commands.runOnce(()-> outtake(),this);
    }
    @Override
    public void periodic(){
        intake.set(power);
    }
}
