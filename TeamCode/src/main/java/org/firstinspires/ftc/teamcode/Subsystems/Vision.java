package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import org.firstinspires.ftc.teamcode.subsytems.DriveBase;


public class Vision extends SubsystemBase {

    private final Limelight3A limelight;
    private LLResult result;
    public Vision(HardwareMap hardwareMap){
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0); //apirltag pipeline index
        limelight.start();
        register();
    }

    @Override
    public void periodic(){
        result = limelight.getLatestResult();
    }
    public boolean hasTarget(){
        return result != null && result.isValid();
    }
    public double getTx(){
        return hasTarget() ? result.getTx() : 0;
    }
}