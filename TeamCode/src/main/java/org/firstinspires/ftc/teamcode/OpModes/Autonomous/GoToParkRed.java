package org.firstinspires.ftc.teamcode.OpModes.Autonomous;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsytems.Intake;
import org.firstinspires.ftc.teamcode.subsytems.Shooter;

@Autonomous(name = "GoToParkRed")
public class GoToParkRed extends OpMode {
    private Intake intake;
    private Shooter shooter;


    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();
    private final Pose startPose = p.of(60,9,90);

    private final Pose park = p.of(9.6,97.33,90);
    private final Pose parkControlPose = p.of(26.31,34.22,90);



    private Path park() {
        return curve(startPose, parkControlPose, park).linear(startPose, park);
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
    private Command autoRoutine() {
        return sequential(
                //shootStationary(),
                follow(follower, park())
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