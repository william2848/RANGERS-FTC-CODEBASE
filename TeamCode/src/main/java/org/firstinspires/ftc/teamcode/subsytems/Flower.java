package org.firstinspires.ftc.teamcode.subsytems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.Commands;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.hardware.servos.ServoEx;

public class    Flower extends SubsystemBase {

    private ServoEx leftFlip;
    private ServoEx rightFlip;

    public Flower(HardwareMap hardwareMap){
        leftFlip = new ServoEx(hardwareMap, "leftFlip");
        rightFlip = new ServoEx(hardwareMap, "rightFlip");
        register();
    }
    public void setFlippers(double pos){
        this.leftFlip.set(pos);
       this.rightFlip.set(pos);
    }

    public Command lockedUp() {
        return Commands.runOnce(() -> setFlippers(1.0), this);
    }

    public Command flippedDown() {
        return Commands.runOnce(() -> setFlippers(0.05), this);
    }
    public double getLeftPosition() {
        return leftFlip.getRawPosition();
    }

    public double getRightPosition() {
        return rightFlip.getRawPosition();
    }

}
