package org.firstinspires.ftc.teamcode.subsytems;

import static com.pedropathing.api.Paths.line;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.curves.Line;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDCoefficients;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.Commands;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.controller.PIDController;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;

import org.firstinspires.ftc.teamcode.ContinuousPIDController;
import org.firstinspires.ftc.teamcode.OpModes.Holder;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import lombok.Setter;

public class DriveBase extends SubsystemBase {
    private Follower follower;

    private double targetDist = 0;

    @Setter
    private double targetTx = 0;

    private final PoseFactory p = PoseFactory.degrees(); // add this

    private final PIDController turnController = new PIDController(.025,0,0);


    public DriveBase(HardwareMap hardwareMap) {
        follower = Constants.create(hardwareMap);
        follower.setHeading(Math.toRadians(270));
        register();
    }

    public void manual(double forward, double lateral, double turn){
        DrivePowers powers = ManualDrive.fieldCentric(
                forward,
                lateral,
                turn,
                follower.pose().heading() + Holder.headingOffset()
        );
        follower.manual(powers);
    }

    public void robotOrientedManual(double forward, double lateral, double turn){
        follower.manual(forward, lateral, turn);
    }
    public void periodic(){
        follower.update();
        //telemetry this("Pose","x " + follower.pose().x() + " y " + follower.pose().y());
        //    }
    }

    private Path getPath(Pose target){
        return line(follower.pose(),target).linear(follower.pose(),target);
    }

    public FollowPathCommand driveTo(Pose target){
        return new FollowPathCommand(follower, getPath(target));
    }
    public FollowPathCommand followPath(Path path){
        return new FollowPathCommand(follower, path);
    }
    public void setHeading(double heading){
        follower.setHeading(Math.toRadians(heading));
    }
    public void setPosition(Pose pos){
        Pose temp = pos;
        //temp.withHeading(Math.toRadians(pos.heading()));
        follower.setPose(temp);
    }
    public double getTargetDist(){
        return targetDist;
    }
    public void resetOdo(){
        if(Holder.getAlliance() == Holder.Alliance.BLUE){
            follower.setX(31);
            follower.setY(140);
        } else{
            follower.setX(58);
            follower.setY(12);
        }


    }
    public double getX() {
        return follower.pose().x();
    }

    public double getY() {
        return follower.pose().y();
    }

    public double getHeading() {
        return Math.toDegrees(follower.pose().heading());
    }

    private boolean atTurnTarget(){
        return Math.abs(targetTx)<1;
    }

    public Command autoAlign(){
        return Commands.startRun(()->turnController.setSetPoint(0),
                ()->robotOrientedManual(0,0,turnController.calculate(targetTx,0)),this);
                //.interruptOn(()->atTurnTarget());
    }

    public Command idle(){
        return Commands.runOnce(()->{},this);
    }
    public Command driveFor(double forward, double lateral, long millis) {
        return new RunCommand(() -> robotOrientedManual(forward, lateral, 0), this)
                .withTimeout(millis)
                .andThen(Commands.runOnce(() -> robotOrientedManual(0, 0, 0), this));
    }




}
