package org.firstinspires.ftc.teamcode.OpModes;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.seattlesolvers.solverslib.command.CommandScheduler;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;

import org.firstinspires.ftc.teamcode.subsytems.DriveBase;
import org.firstinspires.ftc.teamcode.subsytems.Intake;
import org.firstinspires.ftc.teamcode.subsytems.Shooter;

@Autonomous(name = "OneTipLeave", preselectTeleOp = "main")
public class OneTipLeave extends LinearOpMode {

    private Intake intake;
    private Shooter shooter;
    private DriveBase driveBase;

    @Override
    public void runOpMode() {
        CommandScheduler.getInstance().reset();
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap);
        driveBase = new DriveBase(hardwareMap);

        waitForStart();

        CommandScheduler.getInstance().schedule(
                new SequentialCommandGroup(
                        shooter.shoot().withTimeout(3000),
                        intake.runIntake(),
                        new WaitCommand(3000),
                        intake.stopIntake(),
                        shooter.idle(),
                        driveBase.driveFor(0,0.5,1750),
                        driveBase.driveFor(0.5, 0, 2000),
                        driveBase.driveFor(0,0.5,750),
                        driveBase.driveFor(0.2,0,750)
                )
        );

        while (opModeIsActive()) {
            CommandScheduler.getInstance().run();
            telemetry.update();
        }
    }
}