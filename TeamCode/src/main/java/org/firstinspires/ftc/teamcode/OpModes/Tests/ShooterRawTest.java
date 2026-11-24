package org.firstinspires.ftc.teamcode.OpModes.Tests;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "TESTMOTORS")
public class ShooterRawTest extends LinearOpMode {
    @Override
    public void runOpMode() {
        DcMotorEx left = hardwareMap.get(DcMotorEx.class, "leftShooter");
        DcMotorEx right = hardwareMap.get(DcMotorEx.class, "rightShooter");
        DcMotorEx topLeft = hardwareMap.get(DcMotorEx.class, "shooterExtra");
        DcMotorEx intake = hardwareMap.get(DcMotorEx.class,"intake");
        waitForStart();
        while (opModeIsActive()) {

            left.setPower(gamepad1.a ? 1.0 : 0);
            right.setPower(gamepad1.b ? 1.0 : 0);//inv
            topLeft.setPower(gamepad1.y ? 1.0 : 0);//inv
            intake.setPower(gamepad1.x ? 1.0 : 0);
            telemetry.addData("left vel", left.getVelocity());
            telemetry.addData("Left Port", left.getPortNumber());
            telemetry.addData("right vel", right.getVelocity());
            telemetry.addData("Right port", right.getPortNumber());
            telemetry.addData("topLeft vel",topLeft.getVelocity());
            telemetry.addData("topLeft port", topLeft.getPortNumber());
            telemetry.addData("intake power", intake.getPower());
            telemetry.addData("intake port", intake.getPortNumber());

            telemetry.update();
        }
    }
}
