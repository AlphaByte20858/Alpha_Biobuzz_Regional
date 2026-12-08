package org.firstinspires.ftc.teamcode.hardware.robot.Subsytems;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Testes.Teste_ShooterConfig;
import org.firstinspires.ftc.teamcode.Testes.Teste_ShooterSubsystem;


@TeleOp(name = "Shooter PIDF Tuning", group = "TeleOp")
public class ShooterTuningOpMode extends LinearOpMode {

    private boolean shooterOn = false;
    private boolean lastA = false, lastX = false, lastUp = false, lastDown = false;

    @Override
    public void runOpMode() {
        for (LynxModule hub : hardwareMap.getAll(LynxModule.class)) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);
        }
        TelemetryManager telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        Teste_ShooterSubsystem shooter = new Teste_ShooterSubsystem(hardwareMap,    "mtShooter");

        telemetry.addLine("Abre o Panels");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.a && !lastA) { shooterOn = !shooterOn; shooter.setEnabled(shooterOn); }
            lastA = gamepad1.a;

            if (gamepad1.x && !lastX) {
                shooter.setMode(shooter.getMode() == Teste_ShooterSubsystem.Mode.CUSTOM_PIDF
                        ? Teste_ShooterSubsystem.Mode.NATIVE_PIDF : Teste_ShooterSubsystem.Mode.CUSTOM_PIDF);
                shooter.setEnabled(false);
                shooterOn = false;
            }
            lastX = gamepad1.x;

            if (gamepad1.dpad_up && !lastUp) Teste_ShooterConfig.TARGET_RPM += 100;
            lastUp = gamepad1.dpad_up;
            if (gamepad1.dpad_down && !lastDown) Teste_ShooterConfig.TARGET_RPM = Math.max(0, Teste_ShooterConfig.TARGET_RPM - 100);
            lastDown = gamepad1.dpad_down;

            shooter.update();
            if (gamepad1.left_bumper) shooter.simulateDisturbance();

            shooter.sendTelemetry(telemetry);
            telemetryM.debug("RPM atual", shooter.getCurrentRPM());
            telemetryM.debug("RPM alvo", Teste_ShooterConfig.TARGET_RPM);
            telemetryM.update(telemetry);
        }
        shooter.stop();
    }
}