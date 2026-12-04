package org.firstinspires.ftc.teamcode.OpModes;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.Commands;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.command.button.GamepadButton;
import com.seattlesolvers.solverslib.command.button.Trigger;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import static org.firstinspires.ftc.teamcode.OpModes.Holder.*;

import org.firstinspires.ftc.teamcode.Subsystems.AutoAline;
import org.firstinspires.ftc.teamcode.subsytems.DriveBase;
import org.firstinspires.ftc.teamcode.subsytems.Intake;
import org.firstinspires.ftc.teamcode.subsytems.Shooter;
import org.firstinspires.ftc.teamcode.subsytems.Flower;
import org.firstinspires.ftc.teamcode.subsystems.Vision;
@TeleOp(name = "main")
public class mainOpMode extends CommandOpMode {

    private DriveBase driveBase;
    private Intake intake;

    private Shooter shooter;
    private Flower flower;
    boolean isLocked = false;
    private Vision vision;


    private Trigger shootTrigger;
    private Trigger outtakeTrigger;
    private Trigger flowerTrigger;

    private Trigger autoAlign;
    private GamepadEx driver;
    //private GamepadEx operator = new GamepadEx(gamepad2);
    public void initialize(){
        reset();


        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap);
        driveBase = new DriveBase(hardwareMap);
        flower = new Flower(hardwareMap);
        vision = new Vision(hardwareMap);


        driver = new GamepadEx(gamepad1);

//
        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER)
                .whenPressed(intake.runIntake())
                .whenReleased(intake.stopIntake());


        shootTrigger = new Trigger(()->driver.getButton(GamepadKeys.Button.RIGHT_BUMPER)
                && shooter.readyToShoot()
                && shooter.getIsOpen())
                .whenActive(new WaitCommand(750).andThen(intake.runIntake()));

        outtakeTrigger = new Trigger(()->gamepad1.left_trigger_pressed)
                .whenActive(()->schedule(intake.reverseIntake()))
                .whenInactive(()->schedule(intake.stopIntake()));

        flowerTrigger = new Trigger(() -> gamepad1.dpad_down)
                .whenActive(() -> {
                    isLocked = !isLocked;
                    if (isLocked) {
                        schedule(flower.lockedUp());
                    } else {
                        schedule(flower.flippedDown());
                    }
                });

        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER)
                .whenPressed(shooter.shoot())
                .whenReleased(shooter.idle())
                .whenReleased(intake.stopIntake());
        driver.getGamepadButton(GamepadKeys.Button.DPAD_UP)
                .whenPressed(()->driveBase.setHeading(0));


        driver.getGamepadButton(GamepadKeys.Button.A)
            .whileHeld(new AutoAline(vision,driveBase).withTimeout(2000));
//
//        driver.getGamepadButton(GamepadKeys.Button.DPAD_DOWN)
//                .whenPressed(()->driveBase.resetOdo());



        driveBase.setDefaultCommand(new RunCommand(()->driveBase.manual(
                driver.getLeftY(),
                -driver.getLeftX(),
                -driver.getRightX()*.66
        ),driveBase));




    }
    @Override
    public void waitForStart(){
        while (!isStarted() && !isStopRequested()) {
            driver.readButtons();
            if(driver.getButton(GamepadKeys.Button.B))
                Holder.setAlliance(Holder.Alliance.RED);
            if(driver.getButton(GamepadKeys.Button.X))
                Holder.setAlliance(Holder.Alliance.BLUE);

//            if (driver.getButton(GamepadKeys.Button.B)) {
//                Holder.setAlliance(Holder.Alliance.BLUE);
//            }
//            if (driver.getButton(GamepadKeys.Button.Y)) {
//                Holder.setAlliance(Holder.Alliance.RED);
//            }
            if (Holder.getAlliance() == Alliance.BLUE){
                driveBase.setHeading(90);
            } else{
                driveBase.setHeading(270);
            }
            telemetry.addData("Current Alliance: " , Holder.getAlliance());
            telemetry.addLine("Press B for RED\n press Y for BLUE");
            telemetry.update();
        }
    }
    @Override
    public void run(){
        super.run();
        //shooter.setTargetDist(driveBase.getTargetDist());
    }
}