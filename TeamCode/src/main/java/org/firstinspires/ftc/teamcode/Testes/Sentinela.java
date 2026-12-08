package org.firstinspires.ftc.teamcode.Testes;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.hardware.robot.RobotTelemetry;
import org.firstinspires.ftc.teamcode.hardware.robot.Subsytems.DriveBaseSubsystem;
import org.firstinspires.ftc.teamcode.interfaces.OptimizedOpMode;
import org.firstinspires.ftc.teamcode.hardware.robot.RobotHardware;
import org.firstinspires.ftc.teamcode.hardware.robot.Subsytems.IntakeSubsytem;

@TeleOp(name = "Sentinela")
public class Sentinela extends OptimizedOpMode {

    RobotHardware Robot = new RobotHardware();
    IntakeSubsytem intake = new IntakeSubsytem(Robot);
    RobotTelemetry robotTelemetry = new RobotTelemetry(Robot);
    DriveBaseSubsystem driveBase = new DriveBaseSubsystem(Robot);

    @Override
    public void init() {
        Robot.init(hardwareMap);
        intake.init();
        robotTelemetry.init();
        driveBase.init();
    }

    @Override
    public void loop() {

        intake.periodic();
        robotTelemetry.periodic();
        keybinds();


    }

    @Override
    public void keybinds() {
        gamepad1Keybinds();
        gamepad2Keybinds();
    }

    @Override
    public void gamepad1Keybinds() {
        intake.manualControl(gamepad1.right_trigger > 0.2,gamepad1.left_trigger > 0.2 );
        driveBase.driveControl(gamepad1.left_stick_y,gamepad1.left_stick_x,gamepad1.right_stick_x,gamepad1.right_bumper);
    }

    @Override
    public void gamepad2Keybinds() {

    }
}
