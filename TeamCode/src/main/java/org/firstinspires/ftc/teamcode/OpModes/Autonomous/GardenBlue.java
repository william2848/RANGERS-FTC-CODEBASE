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
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

@Autonomous(name = "GardenBlue")
public class GardenBlue extends OpMode {
    private Intake intake;
    private Shooter shooter;


    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();
    private final Pose startPose = p.of(83.3, 131.8, 270);
    private final Pose Pose1 = p.of(84.01, 113.6, 270);
    private final Pose Pose2 = p.of(132.24, 113.61, 90);
    private final Pose Pose3 = p.of(133.66, 135.41, 90);
    private final Pose Pose4 = p.of(81.05, 9.8, 90);
    private final Pose controlPose4 = p.of(117.66, 40.58, 90);
    private final Pose Pose5 = p.of(111.19, 31.65, 90);
    private final Pose Pose6 = p.of(124, 74.6, 90);
    private final Pose pose7 = p.of(134.61, 39.87, 270);






    private Path first(){
        return line(startPose, Pose1).linear(startPose,Pose1);
    }
    private Path second(){
        return line(Pose1, Pose2).linear(Pose1, Pose2);
    }
    private Path third(){
        return line(Pose2, Pose3).linear(Pose2, Pose3);
    }
    private Path fourth(){
        return curve(Pose3, controlPose4, Pose4).linear(Pose3,Pose4);
    }
    private Path fifth(){
        return line(Pose4, Pose5).linear(Pose4,Pose5);
    }
    private Path sixth(){
        return line(Pose5, Pose6).linear(Pose5,Pose6);
    }
    private Path seventh(){
        return line(Pose6, pose7).linear(Pose6,pose7);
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
    private Command intakeToGarden (){
        return parallel(
                follow(follower, third()),
                sequential(
                        instant(() -> intake.runIntake()),
                        waitMs(3000),
                        instant(() -> intake.stopIntake())
                )

        );
    }


    private Command autoRoutine() {
        return sequential(
                waitMs(1000),
              //  shootStationary(),
                follow(follower, first()),
                follow(follower, second()),
              follow(follower,third()),
              //  intakeToGarden(),
                follow(follower, fourth()),
                //shootStationary(),
                follow(follower, fifth()),
                follow(follower, sixth()),
                follow(follower, seventh())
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