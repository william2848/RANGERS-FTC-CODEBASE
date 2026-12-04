package org.firstinspires.ftc.teamcode.subsytems;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.RobotLog;
import com.seattlesolvers.solverslib.command.SubsystemBase;

import java.util.List;

import lombok.Getter;

public class Vision extends SubsystemBase{

        private Limelight3A limelight;

        @Getter private double targetTx = 0;

        private double tagCount = 0;

    private LLResult result;
       public Vision(HardwareMap hardwareMap){
           limelight = hardwareMap.get(Limelight3A.class, "limelight");
           result = limelight.getLatestResult();
           limelight.start();
            register();
        }

        public void periodic(){
           result = limelight.getLatestResult();


           if (result.isValid() && result !=null){
               targetTx = result.getTx();
               List<LLResultTypes.FiducialResult> tags = result.getFiducialResults();
               tagCount = tags.size();
           } else{
               tagCount = 0;
               targetTx = 0;
           }

           RobotLog.dd("Tx","" + targetTx);
           RobotLog.dd("TagCount", "" + tagCount);
        }

        public void setPipeLine(int line){
           limelight.pipelineSwitch(line);
        }
}
