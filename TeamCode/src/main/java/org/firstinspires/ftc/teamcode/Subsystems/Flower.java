package org.firstinspires.ftc.teamcode.subsytems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.Commands;
import com.seattlesolvers.solverslib.command.Subsystem;
import com.seattlesolvers.solverslib.command.SubsystemBase;

public class Flower {
         private Servo leftFlip;
         private Servo rightFlip;

    public Flower(HardwareMap hardwareMap){
        leftFlip = hardwareMap.get(Servo.class, "leftFlip");
        rightFlip = hardwareMap.get(Servo.class, "rightFlip");

    }

    public Command lockedUp(){

      return Commands.runOnce(()-> Flippers(1), (Subsystem) this);
    }

    public Command flippedDown(){

        return Commands.runOnce(()-> Flippers(0), (Subsystem) this);
    }


    private void Flippers(int pos) {
        leftFlip.setPosition(pos);
        rightFlip.setPosition(pos);
    }






}
