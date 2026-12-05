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
                        driveBase.driveForward(0.5,1000)
                )
        );

        while (opModeIsActive()) {
            CommandScheduler.getInstance().run();
            telemetry.update();
        }
    }
}