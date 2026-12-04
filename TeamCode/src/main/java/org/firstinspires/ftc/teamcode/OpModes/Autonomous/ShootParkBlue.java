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

@Autonomous(name = "ShootParkBlue")
public class ShootParkBlue extends OpMode {
    private Intake intake;
    private Shooter shooter;


    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();
    private final Pose startPose = p.of(83.3, 131.8, 270);
    private final Pose shootPose = p.of(85.05, 117.8, 270);
    private final Pose controlPose = p.of(119.5, 105.5, 270);
    private final Pose park = p.of(135.5, 38.5, 270);



    private Path shoot(){
        return line(startPose, shootPose).linear(startPose,shootPose);
    }

    private Path park() {
        return curve(shootPose, controlPose, park).linear(shootPose, park);
    }

    private Command shootStationary(){
        return sequential(

                instant(() -> shooter.shoot()),
                waitMs(3000),
                instant(() -> intake.runIntake()),
                waitMs(5000),
                instant(() -> shooter.idle()),
                instant(() -> intake.stopIntake()));
    }

    private Command autoRoutine() {
        return sequential(
                follow(follower, shoot()),
                shootStationary(),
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
    }




}
