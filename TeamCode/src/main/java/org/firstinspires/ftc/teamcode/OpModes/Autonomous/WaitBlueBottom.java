package org.firstinspires.ftc.teamcode.OpModes.Autonomous;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import static com.pedropathing.api.Paths.*;
import com.pedropathing.paths.Path;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsytems.Intake;
import org.firstinspires.ftc.teamcode.subsytems.Shooter;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

@Autonomous(name = "WaitBlueBottom")
public class WaitBlueBottom extends OpMode {
    private Intake intake;
    private Shooter shooter;


    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();
    private final Pose startPose = p.of(81.2, 8.4, 90);
    private final Pose Pose1 = p.of(80.71, 41.05, 90);
    private final Pose ControlPose = p.of(108.83, 32.03, 90);
    private final Pose Pose2 = p.of(134.78, 42.44, 270);






    private Path first(){
        return line(startPose, Pose1).linear(startPose,Pose1);
    }
    private Path second(){
        return curve(Pose1, ControlPose, Pose2).linear(Pose1, Pose2);
    }





    private Command shootStationary(){
        return sequential(
                instant(() -> shooter.shoot()),
                waitMs(2000),
                instant(() -> intake.runIntake()),
                waitMs(3000),
                instant(() -> shooter.idle()),
                instant(() -> intake.stopIntake()));
    }
    private Command intakeStationary (){
        return sequential(
                instant(()->intake.runIntake()),
                waitMs(2000),
                instant(()->intake.stopIntake())
        );
    }


    private Command autoRoutine() {
        return sequential(
                waitMs(10000),
                shootStationary(),
                follow(follower, first()),
                waitMs(3000),
                follow(follower, second())
        );
    }


    @Override
    public void init() {
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap);

        Scheduler.reset();

        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        follower.update();

    }


    @Override
    public void start() {
        schedule(autoRoutine());
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();
        shooter.periodic();
        intake.periodic();
    }




}