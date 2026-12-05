package org.firstinspires.ftc.teamcode.OpModes.TeleOp;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.command.button.Trigger;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import static org.firstinspires.ftc.teamcode.OpModes.Holder.*;

import org.firstinspires.ftc.teamcode.OpModes.Holder;
import org.firstinspires.ftc.teamcode.subsytems.DriveBase;
import org.firstinspires.ftc.teamcode.subsytems.Flower;
import org.firstinspires.ftc.teamcode.subsytems.Intake;
import org.firstinspires.ftc.teamcode.subsytems.Shooter;
import org.firstinspires.ftc.teamcode.subsytems.Vision;

@TeleOp(name = "main")
public class mainOpMode extends CommandOpMode {

    private DriveBase driveBase;
    private GamepadEx driver;
    private Intake intake;
    private Shooter shooter;
    private Flower flower;

    private Vision vision;
    private boolean flowerLocked = true;
    private Trigger shootTrigger;
    private Trigger outtakeTrigger;

    private Trigger autoAlign;



    private GamepadEx operator;
    @Override
    public void initialize(){
        driveBase = new DriveBase(hardwareMap);
        driver = new GamepadEx(gamepad1);
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap);
        flower = new Flower(hardwareMap);
        operator  = new GamepadEx(gamepad2);
        vision = new Vision(hardwareMap);

        driveBase.setDefaultCommand(new RunCommand(()->driveBase.manual(
                driver.getLeftY(),
                -driver.getLeftX(),
                -driver.getRightX()*.66
        ),driveBase));

        shootTrigger = new Trigger(()->driver.getButton(GamepadKeys.Button.RIGHT_BUMPER)
                && shooter.readyToShoot()
                && shooter.getIsOpen())
                .whenActive(new WaitCommand(750).andThen(intake.runIntake()));

        outtakeTrigger = new Trigger(()->gamepad1.left_trigger_pressed)
                .whenActive(()->schedule(intake.reverseIntake()))
                .whenInactive(()->schedule(intake.stopIntake()));

        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER)
                .whenPressed(intake.runIntake())
                .whenReleased(intake.stopIntake());
        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER)
                .whenPressed(shooter.shoot())
                .whenReleased(shooter.idle())
                .whenReleased(intake.stopIntake());

        driver.getGamepadButton(GamepadKeys.Button.A)
                .whenPressed(driveBase.driveTo(new Pose(0,0,0)));
        driver.getGamepadButton(GamepadKeys.Button.DPAD_DOWN)
                .whenPressed(new InstantCommand(() -> {
                    flowerLocked = !flowerLocked;
                    schedule(flowerLocked ? flower.lockedUp() : flower.flippedDown());
                }));
        driver.getGamepadButton(GamepadKeys.Button.Y)
                .whileHeld(driveBase.autoAlign());

        driver.getGamepadButton(GamepadKeys.Button.DPAD_UP)
                .whenPressed(()->driveBase.setHeading(0));

        waitForStart();
    }


    @Override
    public void waitForStart() {
        while (!isStarted() && !isStopRequested()) {
            driver.readButtons();
            if (driver.getButton(GamepadKeys.Button.B)) {
                Holder.setAlliance(Holder.Alliance.RED);
                vision.setPipeLine(0);
            }
            if (driver.getButton(GamepadKeys.Button.X)) {
                Holder.setAlliance(Holder.Alliance.BLUE);
                vision.setPipeLine(1);
            }

            if (Holder.getAlliance() == Alliance.BLUE) {
                driveBase.setHeading(270);
            } else {
                driveBase.setHeading(90);
            }

            telemetry.addData("Alliance", Holder.getAlliance());
            telemetry.update();
        }
    }

    @Override
    public void run() {
        driver.readButtons();
        super.run();
        //drivebase
        telemetry.addData("X Position", driveBase.getX());
        telemetry.addData("Y Position", driveBase.getY());
        telemetry.addData("Heading", driveBase.getHeading());

        telemetry.addData("Target Distance", driveBase.getTargetDist());
        //shooter
        telemetry.addData("Target Velocity", shooter.getTargetVelocity());
        telemetry.addData("Flywheel Velocity", shooter.getFlywheelVelocity());
        telemetry.addData("Top Roller Velocity", shooter.getTopRollerVelocity());

        telemetry.addData("Ready To Shoot", shooter.readyToShoot());
        telemetry.addData("Gate Open", shooter.getIsOpen());
//other stuff
        telemetry.addData("Left Flower Position", flower.getLeftPosition());
        telemetry.addData("Right Flower Position", flower.getRightPosition());
        telemetry.addData("Flower Locked", flowerLocked);

        driveBase.setTargetTx(vision.getTargetTx());
        shooter.setTY(vision.getTargetTy());
        //comment out if something happen with vision
        shooter.setTYAdjust(vision.isValid());




        telemetry.update();
    }
}
