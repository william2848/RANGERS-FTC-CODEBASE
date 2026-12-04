package org.firstinspires.ftc.teamcode.Subsystems;

import com.seattlesolvers.solverslib.command.CommandBase;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import org.firstinspires.ftc.teamcode.subsystems.Vision;
import org.firstinspires.ftc.teamcode.subsytems.DriveBase;
public class AutoAline extends CommandBase {
    private Vision vision;
    private DriveBase driveBase;
    private static final double kP = 0.03;
    private static final double TOLERANCE = 1.0;
    public AutoAline(Vision vision, DriveBase driveBase){
        this.vision = vision;
        this.driveBase = driveBase;
        addRequirements(driveBase);
    }

    @Override
    public void execute(){
        double turn = vision.hasTarget() ? vision.getTx() * kP : 0;
        driveBase.robotOrientedManual(0,0,turn);
    }

    @Override
    public boolean isFinished(){
        return vision.hasTarget() && Math.abs(vision.getTx()) < TOLERANCE;
    }
    @Override
    public void end(boolean interrupted){
        driveBase.robotOrientedManual(0,0,0);
    }
}
