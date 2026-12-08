package org.firstinspires.ftc.teamcode.Testes;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "Bumblebee_Teste", group = "TeleOp")
public class BumbleBee_Teste extends LinearOpMode {

    private DcMotorEx mtIntake, mtTransmi;
    private DcMotor MEF, MDF, MET, MDT;
    private Teste_ShooterSubsystem shooter;
    private TelemetryManager telemetryM;

    private boolean shooterOn = false;
    private boolean lastX = false, lastY = false, lastUp = false, lastDown = false;

    @Override
    public void runOpMode() {

        for (LynxModule hub : hardwareMap.getAll(LynxModule.class)) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);
        }

        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();

        MEF = hardwareMap.get(DcMotor.class, "MEF");
        MDF = hardwareMap.get(DcMotor.class, "MDF");
        MET = hardwareMap.get(DcMotor.class, "MET");
        MDT = hardwareMap.get(DcMotor.class, "MDT");

        mtIntake = hardwareMap.get(DcMotorEx.class, "mtIntake");
        mtTransmi = hardwareMap.get(DcMotorEx.class, "mtTransmi");

        mtIntake.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        mtTransmi.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);

        mtIntake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        mtIntake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        mtTransmi.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        mtTransmi.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        MEF.setDirection(DcMotorSimple.Direction.REVERSE);
        MET.setDirection(DcMotorSimple.Direction.REVERSE);
        MDF.setDirection(DcMotorSimple.Direction.FORWARD);
        MDT.setDirection(DcMotorSimple.Direction.FORWARD);

        shooter = new Teste_ShooterSubsystem(hardwareMap, "mtShooter", "mtRolete");

        waitForStart();

        while (opModeIsActive()) {

            // -- Drive --
            double axial   = -gamepad1.left_stick_y * 0.9;
            double lateral =  gamepad1.left_stick_x * 0.9;
            double yaw     =  gamepad1.right_stick_x * 0.9;

            double pMEF = axial + lateral + yaw;
            double pMDF = axial - lateral - yaw;
            double pMET = axial - lateral + yaw;
            double pMDT = axial + lateral - yaw;

            double max = Math.max(Math.abs(pMEF), Math.abs(pMDF));
            max = Math.max(max, Math.abs(pMET));
            max = Math.max(max, Math.abs(pMDT));

            if (max > 1.0) {
                pMEF /= max;
                pMDF /= max;
                pMET /= max;
                pMDT /= max;
            }

            double multiplicador = gamepad1.right_bumper ? 0.4 : 1.0;
            MotorsPower(pMEF * multiplicador, pMDF * multiplicador,
                    pMET * multiplicador, pMDT * multiplicador);


            shooter();
            intake();
            transmi();


            shooter.sendTelemetry(telemetry);
            telemetryM.debug("RPM atual", shooter.getCurrentRPM());
            telemetryM.debug("RPM alvo", Teste_ShooterConfig.TARGET_RPM);
            telemetryM.debug("Bateria V", shooter.getBatteryVoltage());
            telemetryM.update(telemetry);
        }

        shooter.stop();
    }

    public void MotorsPower(double p1, double p2, double p3, double p4) {
        MEF.setPower(p1);
        MDF.setPower(p2);
        MET.setPower(p3);
        MDT.setPower(p4);
    }

    public void intake() {
        if (gamepad2.right_trigger > 0.2) {
            mtIntake.setPower(-0.5);
        } else if (gamepad2.left_trigger > 0.2) {
            mtIntake.setPower(0.5);
        } else {
            mtIntake.setPower(0);
        }
    }

    public void transmi() {
        boolean feedBlocked = Teste_ShooterConfig.FEED_GATE_ENABLED
                && shooterOn
                && !shooter.isAtSpeed(Teste_ShooterConfig.AT_SPEED_TOLERANCE_RPM)
                && !gamepad2.b;

        if (gamepad2.right_bumper ) {
            mtTransmi.setPower(0.8);
        } else if (gamepad2.left_bumper) {
            mtTransmi.setPower(-0.8);
        } else {
            mtTransmi.setPower(0);
        }
        telemetry.addData("Transmi bloqueado (RPM)", feedBlocked);
        telemetry.addData("transmi: " , mtTransmi.getPower());
    }

    public void shooter() {

        if (gamepad2.x && !lastX) {
            shooterOn = !shooterOn;
            shooter.setEnabled(shooterOn);
        }

        lastX = gamepad2.x;


        if (gamepad2.y && !lastY) {
            shooter.setMode(shooter.getMode() == Teste_ShooterSubsystem.Mode.CUSTOM_PIDF
                    ? Teste_ShooterSubsystem.Mode.NATIVE_PIDF
                    : Teste_ShooterSubsystem.Mode.CUSTOM_PIDF);
            shooter.setEnabled(false);
            shooterOn = false;
        }
        lastY = gamepad2.y;


        if (gamepad2.dpad_up && !lastUp) Teste_ShooterConfig.TARGET_RPM += 100;
        lastUp = gamepad2.dpad_up;
        if (gamepad2.dpad_down && !lastDown) {
            Teste_ShooterConfig.TARGET_RPM = Math.max(0, Teste_ShooterConfig.TARGET_RPM - 100);
        }
        lastDown = gamepad2.dpad_down;


        if (gamepad2.a) {
            shooterOn = false;
            shooter.runOpenLoop(-0.5);
        } else {
            shooter.update();
        }
    }
}